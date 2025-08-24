package com.example.bank_axoncqrs.web;

import com.example.bank_axoncqrs.api.queries.FindAccountQuery;
import com.example.bank_axoncqrs.query.projection.AccountView;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/accounts")
public class AccountQueryController {

	private final QueryGateway queryGateway;
	private final Map<String, Sinks.Many<AccountView>> streams = new ConcurrentHashMap<>();

	public AccountQueryController(QueryGateway qg) { this.queryGateway = qg; }

	@GetMapping("/{id}")
	public AccountView find(@PathVariable String id) {
		return queryGateway.query(new FindAccountQuery(id), AccountView.class).join();
	}

	@GetMapping(value="/{id}/stream", produces=MediaType.APPLICATION_NDJSON_VALUE)
	public Flux<AccountView> stream(@PathVariable String id) {
		// Get or create the sink for this account ID
		Sinks.Many<AccountView> sink = streams.computeIfAbsent(id, k -> Sinks.many().replay().latest());

		// Query the current state and convert to Flux
		Flux<AccountView> initialState = Mono
				.fromCompletionStage(queryGateway.query(new FindAccountQuery(id), AccountView.class))
				.flatMapMany(account -> account != null ? Flux.just(account) : Flux.empty())
				.subscribeOn(Schedulers.boundedElastic()) // avoid blocking main thread
				.onErrorResume(e -> {
					e.printStackTrace();
					return Flux.empty();
				});

		// Combine initial state with ongoing updates
		return Flux.concat(initialState, sink.asFlux())
				.sample(Duration.ofMillis(200)); // throttle updates
	}

	// publish hook to call from projection (optional)
	public void publish(String id, AccountView view) {
		streams.computeIfAbsent(id, k -> Sinks.many().replay().latest()).tryEmitNext(view);
	}
}

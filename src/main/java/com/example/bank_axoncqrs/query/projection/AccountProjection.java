package com.example.bank_axoncqrs.query.projection;

import com.example.bank_axoncqrs.api.events.AccountOpenedEvent;
import com.example.bank_axoncqrs.api.events.MoneyDepositedEvent;
import com.example.bank_axoncqrs.api.events.MoneyWithdrawnEvent;
import com.example.bank_axoncqrs.api.queries.FindAccountQuery;
import com.example.bank_axoncqrs.query.repo.AccountViewRepository;
import jakarta.transaction.Transactional;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

@Component
@ProcessingGroup("account-projectors")
public class AccountProjection {

	private final AccountViewRepository repo;

	public AccountProjection(AccountViewRepository repo) {
		this.repo = repo;
	}

	@EventHandler
	@Transactional
	public void on(AccountOpenedEvent evt) {
		repo.save(new AccountView(evt.accountId(), evt.owner(), 0));
	}

	@EventHandler
	@Transactional
	public void on(MoneyDepositedEvent evt) {
		repo.findById(evt.accountId())
				.ifPresent(v -> { v.setBalance(v.getBalance() + evt.amount()); repo.save(v); });
	}

	@EventHandler
	@Transactional
	public void on(MoneyWithdrawnEvent evt) {
		repo.findById(evt.accountId())
				.ifPresent(v -> { v.setBalance(v.getBalance() - evt.amount()); repo.save(v); });
	}

	// Replays: clean table before replay
	@ResetHandler
	@Transactional
	public void onReset() {
		repo.deleteAll();
	}

	@QueryHandler
	public AccountView handle(FindAccountQuery q) {
		return repo.findById(q.accountId()).orElse(null);
	}
}

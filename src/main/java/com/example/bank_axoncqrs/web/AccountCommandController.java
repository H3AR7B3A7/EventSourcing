package com.example.bank_axoncqrs.web;

import com.example.bank_axoncqrs.api.commands.DepositMoneyCommand;
import com.example.bank_axoncqrs.api.commands.OpenAccountCommand;
import com.example.bank_axoncqrs.api.commands.WithdrawMoneyCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/accounts")
public class AccountCommandController {

	private final CommandGateway commandGateway;

	public AccountCommandController(CommandGateway cg) { this.commandGateway = cg; }

	@PostMapping
	public ResponseEntity<String> open(@RequestParam String owner) {
		String id = UUID.randomUUID().toString();
		commandGateway.sendAndWait(new OpenAccountCommand(id, owner));
		return ResponseEntity.ok(id);
	}

	@PostMapping("/{id}/deposit")
	public void deposit(@PathVariable String id, @RequestParam long amount) {
		commandGateway.sendAndWait(new DepositMoneyCommand(id, amount));
	}

	@PostMapping("/{id}/withdraw")
	public void withdraw(@PathVariable String id, @RequestParam long amount) {
		commandGateway.sendAndWait(new WithdrawMoneyCommand(id, amount));
	}
}

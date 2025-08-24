package com.example.bank_axoncqrs.command.aggregate;

import com.example.bank_axoncqrs.api.commands.*;
import com.example.bank_axoncqrs.api.events.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate(snapshotTriggerDefinition = "accountSnapshotTrigger")
public class BankAccountAggregate {

	@AggregateIdentifier
	private String accountId;

	private String owner;
	private long balance;
	private boolean closed;

	protected BankAccountAggregate() {}

	@CommandHandler
	public BankAccountAggregate(OpenAccountCommand cmd) {
		apply(new AccountOpenedEvent(cmd.accountId(), cmd.owner()));
	}

	@CommandHandler
	public void handle(DepositMoneyCommand cmd) {
		if (closed) throw new IllegalStateException("Account closed");
		apply(new MoneyDepositedEvent(accountId, cmd.amount()));
	}

	@CommandHandler
	public void handle(WithdrawMoneyCommand cmd) {
		if (closed) throw new IllegalStateException("Account closed");
		if (balance < cmd.amount()) throw new IllegalArgumentException("Insufficient funds");
		apply(new MoneyWithdrawnEvent(accountId, cmd.amount()));
	}

	@EventSourcingHandler
	public void on(AccountOpenedEvent evt) {
		this.accountId = evt.accountId();
		this.owner = evt.owner();
		this.balance = 0;
		this.closed = false;
	}

	@EventSourcingHandler
	public void on(MoneyDepositedEvent evt) {
		this.balance += evt.amount();
	}

	@EventSourcingHandler
	public void on(MoneyWithdrawnEvent evt) {
		this.balance -= evt.amount();
	}
}

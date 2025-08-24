package com.example.bank_axoncqrs.api.events;

import org.axonframework.serialization.Revision;

@Revision("1")
public record MoneyDepositedEvent(String accountId, long amount) {}

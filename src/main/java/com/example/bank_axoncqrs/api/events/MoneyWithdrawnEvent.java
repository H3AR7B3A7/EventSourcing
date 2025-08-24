package com.example.bank_axoncqrs.api.events;

import org.axonframework.serialization.Revision;

// We'll evolve this later to V2 to show upcasting
@Revision("1")
public record MoneyWithdrawnEvent(String accountId, long amount) {}

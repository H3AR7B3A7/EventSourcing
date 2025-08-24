package com.example.bank_axoncqrs.api.events;

import org.axonframework.serialization.Revision;

@Revision("1")
public record AccountOpenedEvent(String accountId, String owner) {}

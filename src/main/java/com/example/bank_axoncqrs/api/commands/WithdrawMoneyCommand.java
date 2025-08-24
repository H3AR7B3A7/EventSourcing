package com.example.bank_axoncqrs.api.commands;

import jakarta.validation.constraints.Min;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record WithdrawMoneyCommand(@TargetAggregateIdentifier String accountId, @Min(1) long amount) {}

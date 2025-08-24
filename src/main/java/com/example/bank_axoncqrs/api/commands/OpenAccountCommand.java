package com.example.bank_axoncqrs.api.commands;

import jakarta.validation.constraints.NotBlank;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record OpenAccountCommand(@TargetAggregateIdentifier String accountId, @NotBlank String owner) {}

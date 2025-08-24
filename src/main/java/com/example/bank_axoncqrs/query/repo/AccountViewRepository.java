package com.example.bank_axoncqrs.query.repo;

import com.example.bank_axoncqrs.query.projection.AccountView;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountViewRepository extends JpaRepository<AccountView, String> {}

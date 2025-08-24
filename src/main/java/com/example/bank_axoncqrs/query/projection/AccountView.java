package com.example.bank_axoncqrs.query.projection;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class AccountView {
	@Id
	private String id;
	private String owner;
	private long balance;

	protected AccountView() {}
	public AccountView(String id, String owner, long balance) {
		this.id = id; this.owner = owner; this.balance = balance;
	}
	public String getId(){return id;}
	public String getOwner(){return owner;}
	public long getBalance(){return balance;}
	public void setBalance(long b){this.balance=b;}
}

/*
 * Copyright (c) 2026 Richard Lennert
 * SPDX-License-Identifier: MIT
 */

package dev.rlennert.netbank;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType
@XmlRootElement
public class BankAccount {

	@XmlElement
	private String name;

	@XmlElement
	private String accountNumber;

	@XmlElement
	private String cardNumber;

	@XmlElement
	private double balance;

	@XmlElement
	private String currency;

	public BankAccount() {
	}

	public BankAccount(String name, String accountNumber, String cardNumber, double balance, String currency) {
		this.name = name;
		this.accountNumber = accountNumber;
		this.cardNumber = cardNumber;
		this.balance = balance;
		this.currency = currency;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public String getCardNumber() {
		return cardNumber;
	}

	public void setCardNumber(String cardNumber) {
		this.cardNumber = cardNumber;
	}

	public double getBalance() {
		return balance;
	}

	public void setBalance(double balance) {
		this.balance = balance;
	}

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

}

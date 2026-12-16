/*
 * Copyright (c) 2026 Richard Lennert
 * SPDX-License-Identifier: MIT
 */

package dev.rlennert.netbank;

import java.util.Date;
import java.util.Random;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType
@XmlRootElement
public class TransactionResult {

	@XmlElement
	private String to;

	@XmlElement
	private String from;

	@XmlElement
	private double amount;

	@XmlElement
	private String currency;

	@XmlElement
	private String reference;

	@XmlElement
	private Date timestamp;

	public TransactionResult(String to, String from, double amount, String currency) {
		this.to = to;
		this.from = from;
		this.amount = amount;
		this.currency = currency;
		this.reference = Integer.toHexString(new Random().nextInt()).toUpperCase();
		this.timestamp = new Date();
	}

	public String getTo() {
		return to;
	}

	public void setTo(String to) {
		this.to = to;
	}

	public String getFrom() {
		return from;
	}

	public void setFrom(String from) {
		this.from = from;
	}

	public double getAmount() {
		return amount;
	}

	public void setAmount(double amount) {
		this.amount = amount;
	}

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

	public String getReference() {
		return reference;
	}

	public void setReference(String reference) {
		this.reference = reference;
	}

	public Date getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(Date timestamp) {
		this.timestamp = timestamp;
	}

}

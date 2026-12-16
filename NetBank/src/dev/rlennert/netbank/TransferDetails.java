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

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown=true)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType
@XmlRootElement
public class TransferDetails {

	@XmlElement
	private String to;

	@XmlElement
	private String from;

	@XmlElement
	private double amount;

	@XmlElement
	private String currency;

	@XmlElement
	private String templateName;

	@XmlElement
	private String actionId;

	public TransferDetails() {

	}

	public TransferDetails(String to, String from, double amount, String currency, String templateName,
			String actionId) {
		this.to = to;
		this.from = from;
		this.amount = amount;
		this.currency = currency;
		this.templateName = templateName;
		this.actionId = actionId;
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

	public double getTransactionAmount() {
		return amount;
	}

	public void setTransactionAmount(double transactionAmount) {
		this.amount = transactionAmount;
	}

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

	public String getTemplateName() {
		return templateName;
	}

	public void setTemplateName(String templateName) {
		this.templateName = templateName;
	}

	public String getActionId() {
		return actionId;
	}

	public void setActionId(String actionId) {
		this.actionId = actionId;
	}

}

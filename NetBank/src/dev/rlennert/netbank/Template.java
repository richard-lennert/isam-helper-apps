/*
 * Copyright (c) 2026 Richard Lennert
 * SPDX-License-Identifier: MIT
 */

package dev.rlennert.netbank;

import java.util.UUID;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType
@XmlRootElement
public class Template {

	@XmlElement
	private String templateID;

	@XmlElement
	private String name;

	@XmlElement
	private String accountNumber;

	public Template() {
		templateID = UUID.randomUUID().toString();
	}

	public Template(String name, String accountNumber) {
		templateID = UUID.randomUUID().toString();
		this.name = name;
		this.accountNumber = accountNumber;
	}

	public String getID() {
		return templateID;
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

}

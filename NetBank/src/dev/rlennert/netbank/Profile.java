/*
 * Copyright (c) 2026 Richard Lennert
 * SPDX-License-Identifier: MIT
 */

package dev.rlennert.netbank;

import java.util.ArrayList;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType
@XmlRootElement
public class Profile {

	@XmlElement
	private String fullName;

	@XmlElement
	private String birthDate;

	@XmlElement
	private String phone;

	@XmlElement
	private String address;

	@XmlElement
	private ArrayList<BankAccount> bankAccounts;

	@XmlElement
	private ArrayList<Template> templates;

	public Profile(String fullName, String birthDate, String phone, String address, ArrayList<BankAccount> bankAccounts,
			ArrayList<Template> templates) {
		this.fullName = fullName;
		this.birthDate = birthDate;
		this.phone = phone;
		this.address = address;
		this.bankAccounts = bankAccounts;
		this.templates = templates;
	}

	public Profile() {
	}

	public ArrayList<Template> getTemplates() {
		return templates;
	}

	public void setTemplates(ArrayList<Template> templates) {
		this.templates = templates;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getBirthDate() {
		return birthDate;
	}

	public void setBirthDate(String birthDate) {
		this.birthDate = birthDate;
	}

	public ArrayList<BankAccount> getBankAccounts() {
		return bankAccounts;
	}

	public void setBankAccounts(ArrayList<BankAccount> bankAccounts) {
		this.bankAccounts = bankAccounts;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

}

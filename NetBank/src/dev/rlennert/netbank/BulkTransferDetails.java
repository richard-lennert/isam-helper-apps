/*
 * Copyright (c) 2026 Richard Lennert
 * SPDX-License-Identifier: MIT
 */

package dev.rlennert.netbank;

import java.util.Date;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType
@XmlRootElement
public class BulkTransferDetails {
	
	@XmlElement
	private TransferDetails[] transactions;
	
	@XmlElement
	private String bulkHash;
	
	@XmlElement
	private Date bulkTimestamp;
	
	public BulkTransferDetails() {
		
	}

	public BulkTransferDetails(TransferDetails[] transactions, String bulkHash, Date bulkTimestamp) {
		super();
		this.transactions = transactions;
		this.bulkHash = bulkHash;
		this.bulkTimestamp = bulkTimestamp;
	}

	public TransferDetails[] getTransactions() {
		return transactions;
	}

	public void setTransactions(TransferDetails[] transactions) {
		this.transactions = transactions;
	}

	public String getBulkHash() {
		return bulkHash;
	}

	public void setBulkHash(String bulkHash) {
		this.bulkHash = bulkHash;
	}

	public Date getBulkTimestamp() {
		return bulkTimestamp;
	}

	public void setBulkTimestamp(Date bulkTimestamp) {
		this.bulkTimestamp = bulkTimestamp;
	}

}

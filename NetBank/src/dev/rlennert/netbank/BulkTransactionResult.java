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
public class BulkTransactionResult {

	@XmlElement
	private String reference;

	@XmlElement
	private Date timestamp;

	@XmlElement
	private String bulkHash;

	public BulkTransactionResult(String reference, Date timestamp, String bulkHash) {
		this.reference = reference;
		this.timestamp = timestamp;
		this.bulkHash = bulkHash;
	}

	public BulkTransactionResult() {
		this.reference = Integer.toHexString(new Random().nextInt()).toUpperCase();
		this.timestamp = new Date();
		this.bulkHash = "dummyhash";
	}

	public BulkTransactionResult(String bulkHash) {
		this.reference = Integer.toHexString(new Random().nextInt()).toUpperCase();
		this.timestamp = new Date();
		this.bulkHash = bulkHash;
	}

}

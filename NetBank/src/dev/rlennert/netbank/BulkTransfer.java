/*
 * Copyright (c) 2026 Richard Lennert
 * SPDX-License-Identifier: MIT
 */

package dev.rlennert.netbank;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.servlet.ServletContext;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

@Path("")
public class BulkTransfer {

	private Logger logger = Logger.getLogger("BulkTransfer");
	private static String CLASS = BulkTransfer.class.getSimpleName();

	@Context
	private ServletContext servletContext;

	// Returns the Base64 encoded hash of the bulk transaction object
	private String calculateHash(BulkTransferDetails btd) {

		String separator = "|";

		StringBuilder sb = new StringBuilder(Long.toString(btd.getBulkTimestamp().getTime())).append(separator);

		for (TransferDetails td : btd.getTransactions()) {
			sb.append(td.getActionId()).append(separator).append(td.getCurrency()).append(separator)
					.append(td.getFrom()).append(separator).append(td.getTo()).append(separator)
					.append(td.getTransactionAmount());
		}

		String base = sb.toString();
		byte[] hash = null;

		MessageDigest digest;
		try {
			digest = MessageDigest.getInstance("SHA-256");
			hash = digest.digest(base.getBytes(StandardCharsets.UTF_8));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return new String(Base64.getEncoder().encode(hash), StandardCharsets.UTF_8);
	}

	@POST
	@Path("/transferBulk")
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	public Response transferBulk(BulkTransferDetails btd) {

		logger.logp(Level.INFO, CLASS, "transferBulk()", "Hash: " + btd.getBulkHash());
		logger.logp(Level.INFO, CLASS, "transferBulk()", "Timestamp: " + btd.getBulkTimestamp());

		int i = 0;
		for (TransferDetails td : btd.getTransactions()) {
			logger.logp(Level.INFO, CLASS, "transferBulk()", "Transaction number: " + i);
			logger.logp(Level.INFO, CLASS, "transferBulk()", "From: " + td.getFrom());
			logger.logp(Level.INFO, CLASS, "transferBulk()", "To: " + td.getTo());
			logger.logp(Level.INFO, CLASS, "transferBulk()", "Amount: " + Double.toString(td.getTransactionAmount()));
			logger.logp(Level.INFO, CLASS, "transferBulk()", "Currency: " + td.getCurrency());
			logger.logp(Level.INFO, CLASS, "transferBulk()", "Template Name: " + td.getTemplateName());
			i++;
		}

		return Response.ok(new BulkTransactionResult(btd.getBulkHash())).build();
	}

	@GET
	@Path("/transferBulk")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getBulkTransaction() {
		BulkTransferDetails btd = new BulkTransferDetails();
		TransferDetails[] td = new TransferDetails[3];
		td[0] = new TransferDetails("1234-4321", "8888-7777", 666.666, "JMF", "Custom", "666");
		td[1] = new TransferDetails("5555-6666", "8888-7777", 123.456, "EUR", "template1", "666");
		td[2] = new TransferDetails("7777-8888", "8888-7777", 101.010, "USD", "template2", "666");
		btd.setBulkTimestamp(new Date());
		btd.setTransactions(td);
		btd.setBulkHash(calculateHash(btd));
		return Response.ok(btd).build();
	}

	@POST
	@Path("/hash")
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	public Response createHash(BulkTransferDetails btd) {
		String hash = calculateHash(btd);
		btd.setBulkHash(hash);
		servletContext.setAttribute(hash, btd);
		return Response.ok(btd).build();
	}
	
	//Returns the cached transaction based on the Hash. Make sure to URLencode the Hash in the Query Parameter on the client side
	@GET
	@Path("/hash")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getBulkWithHash(@QueryParam("bulkHash") String bulkHash) {
		logger.logp(Level.INFO, CLASS, "getBulkWithHash()", "Hash: " + bulkHash);
		if (bulkHash == null || "".equals(bulkHash)) {
			return Response.status(Status.NOT_FOUND).build();
		} else {
			BulkTransferDetails btd = (BulkTransferDetails) servletContext.getAttribute(bulkHash);
			return Response.ok(btd).build();
		}
	}

}

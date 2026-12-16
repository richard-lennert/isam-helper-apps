/*
 * Copyright (c) 2026 Richard Lennert
 * SPDX-License-Identifier: MIT
 */

package dev.rlennert.netbank;

import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("")
public class DemoTransfer {

	private Logger logger = Logger.getLogger("DemoTransfer");
	private static String CLASS = DemoTransfer.class.getSimpleName();

	@POST
	@Path("/transfer")
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	public Response transfer(@FormParam("amount") double transactionAmount,
			@FormParam("currency") String currency, @FormParam("from") String from, @FormParam("to") String to,
			@FormParam("templateName") String templateName) {
		logger.logp(Level.INFO, CLASS, "transfer()", "From: " + from);
		logger.logp(Level.INFO, CLASS, "transfer()", "To: " + to);
		logger.logp(Level.INFO, CLASS, "transfer()", "Amount: " + Double.toString(transactionAmount));
		logger.logp(Level.INFO, CLASS, "transfer()", "Currency: " + currency);
		logger.logp(Level.INFO, CLASS, "transfer()", "Template Name: " + templateName);
		return Response.ok(new TransactionResult(to, from, transactionAmount, currency)).build();
	}

	@POST
	@Path("/transferJSON")
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	public Response transferJSON(TransferDetails td) {
		logger.logp(Level.INFO, CLASS, "transfer()", "From: " + td.getFrom());
		logger.logp(Level.INFO, CLASS, "transfer()", "To: " + td.getTo());
		logger.logp(Level.INFO, CLASS, "transfer()", "Amount: " + Double.toString(td.getTransactionAmount()));
		logger.logp(Level.INFO, CLASS, "transfer()", "Currency: " + td.getCurrency());
		logger.logp(Level.INFO, CLASS, "transfer()", "Template Name: " + td.getTemplateName());
		return Response.ok(new TransactionResult(td.getTo(), td.getFrom(), td.getTransactionAmount(), td.getCurrency()))
				.build();
	}
	
	@POST
	@Path("/transferJSON/alt")
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	public Response transferJSONAlternate(TransferDetails td) {
		return this.transferJSON(td);
	}

	@GET
	@Path("/transfer")
	@Produces(MediaType.TEXT_PLAIN)
	public Response test() {
		return Response.ok("Hello from transfer REST service!").build();
	}

	@GET
	@Path("/transferJSON")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSample() {
		return Response.ok(new TransferDetails("1234-4321", "8888-7777", 666.666, "JMF", "Custom", "666")).build();
	}

}
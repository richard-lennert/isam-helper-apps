/*
 * Copyright (c) 2026 Richard Lennert
 * SPDX-License-Identifier: MIT
 */

package dev.rlennert.dummyemv;

import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

@Path("")
public class DummyEMV {

	private Logger logger = Logger.getLogger("DummyEMV");
	private static String CLASS = DummyEMV.class.getSimpleName();

	@Path("/authnAlt")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	public Response authenticateDefectAlt(@FormParam("otp") String otp) {
		logger.logp(Level.INFO, CLASS, "authenticateDefectAlt()", "EMV Authentication Service called with totp: " + otp);
		if (Integer.parseInt(otp) % 2 == 0) {
			logger.logp(Level.INFO, CLASS, "authenticateDefectAlt()", "EMV Authn successful.");
			return Response.status(Status.OK).build();
		} else {
			logger.logp(Level.INFO, CLASS, "authenticateDefectAlt()", "EMV Authn failed.");
			return Response.status(Status.FORBIDDEN).header("Content-Length", 0).build();
		}
	}

	@Path("/authzAlt")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	public Response authorizeDefectAlt(@FormParam("amount") double amount, @FormParam("otp") String otp) {
		logger.logp(Level.INFO, CLASS, "authorizeDefectAlt()",
				"EMV Authorization Service called with amount: " + amount + " OTP: " + otp);
		if (Integer.parseInt(otp) % 2 == 0) {
			logger.logp(Level.INFO, CLASS, "authorizeDefectAlt()", "EMV Authz successful.");
			return Response.status(Status.OK).build();
		} else {
			logger.logp(Level.INFO, CLASS, "authorizeDefectAlt()", "EMV Authz failed.");
			return Response.status(Status.FORBIDDEN).header("Content-Length", 0).build();
		}
	}

	@Path("/authn")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_PLAIN)
	public Response authenticate(@FormParam("otp") String otp) {
		logger.logp(Level.INFO, CLASS, "authenticate()", "EMV Authentication Service called with totp: " + otp);
		if (Integer.parseInt(otp) % 2 == 0) {
			logger.logp(Level.INFO, CLASS, "authenticate()", "EMV Authn successful.");
			return Response.ok("SUCCESS").build();
		} else {
			logger.logp(Level.INFO, CLASS, "authenticate()", "EMV Authn failed.");
			return Response.ok("FAILURE").build();
		}
	}

	@Path("/authz")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Produces(MediaType.TEXT_PLAIN)
	public Response authorize(@FormParam("amount") double amount, @FormParam("otp") String otp) {
		logger.logp(Level.INFO, CLASS, "authorize()",
				"EMV Authorization Service called with amount: " + amount + " OTP: " + otp);
		if (Integer.parseInt(otp) % 2 == 0) {
			logger.logp(Level.INFO, CLASS, "authorize()", "EMV Authz successful.");
			return Response.ok("SUCCESS").build();
		} else {
			logger.logp(Level.INFO, CLASS, "authorize()", "EMV Authz failed.");
			return Response.ok("FAILURE").build();
		}
	}
}

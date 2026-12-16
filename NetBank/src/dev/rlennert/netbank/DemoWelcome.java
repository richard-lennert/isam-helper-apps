/*
 * Copyright (c) 2026 Richard Lennert
 * SPDX-License-Identifier: MIT
 */

package dev.rlennert.netbank;

import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/welcome")
public class DemoWelcome {

	private Logger logger = Logger.getLogger("DemoWelcome");
	private static String CLASS = DemoWelcome.class.getSimpleName();

	@Context
	private ServletContext servletContext;

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public Response getWelcomeProfile(@Context HttpServletRequest req) {
		String userName = req.getHeader("iv-user");
		if (userName == null) {
			logger.logp(Level.INFO, CLASS, "getWelcomeProfile()", "Remote user was null.");
		}
		logger.logp(Level.INFO, CLASS, "getWelcomeProfile()", "Returning welcome profile...");
		Profile profile = (Profile) servletContext.getAttribute(userName);
		return Response.ok(profile).build();
	}

}

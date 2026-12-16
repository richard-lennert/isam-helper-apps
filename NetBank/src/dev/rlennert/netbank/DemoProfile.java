/*
 * Copyright (c) 2026 Richard Lennert
 * SPDX-License-Identifier: MIT
 */

package dev.rlennert.netbank;

import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

@Path("/profile")
public class DemoProfile {

	private Logger logger = Logger.getLogger("DemoProfile");
	private static String CLASS = DemoProfile.class.getSimpleName();

	@Context
	private ServletContext servletContext;

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public Response getProfile(@Context HttpServletRequest req) {
		String userName = req.getHeader("iv-user");
		if (userName == null) {
			logger.logp(Level.INFO, CLASS, "getProfile()", "Remote user was null.");
		}
		logger.logp(Level.INFO, CLASS, "getProfile()", "Returning profile...");
		Profile profile = (Profile) servletContext.getAttribute(userName);

		if (profile != null) {
			return Response.ok(profile).build();
		} else {
			return Response.status(Status.NOT_FOUND).build();
		}
	}

	@GET
	@Path("/templates")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTemplates(@Context HttpServletRequest req) {
		String userName = req.getHeader("iv-user");
		if (userName == null) {
			logger.logp(Level.INFO, CLASS, "getTemplates()", "Remote user was null.");
		}
		logger.logp(Level.INFO, CLASS, "getTemplates()", "Returning templates...");
		Profile profile = (Profile) servletContext.getAttribute(userName);
		return Response.ok(profile.getTemplates()).build();
	}

	@POST
	@Path("/templates")
	@Consumes(MediaType.APPLICATION_JSON)
	public Response addTemplate(@Context HttpServletRequest req, Template t) {
		String userName = req.getHeader("iv-user");
		if (userName == null) {
			logger.logp(Level.INFO, CLASS, "addTemplate()", "Remote user was null.");
		}
		logger.logp(Level.INFO, CLASS, "addTemplate()", "Adding template...");
		Profile profile = (Profile) servletContext.getAttribute(userName);
		profile.getTemplates().add(new Template(t.getName(), t.getAccountNumber()));
		return Response.ok().build();
	}

	@DELETE
	@Path("/templates/{id}")
	@Consumes(MediaType.APPLICATION_JSON)
	public Response deleteTemplate(@Context HttpServletRequest req, @PathParam("id") String id) {
		String userName = req.getHeader("iv-user");
		if (userName == null) {
			logger.logp(Level.INFO, CLASS, "deleteTemplate()", "Remote user was null.");
		}
		logger.logp(Level.INFO, CLASS, "deleteTemplate()", "Removing template...");
		Profile profile = (Profile) servletContext.getAttribute(userName);
		boolean result = profile.getTemplates().removeIf(template -> template.getID().equals(id));
		logger.logp(Level.INFO, CLASS, "deleteTemplate()", "Elements were removed: " + result);
		return Response.ok().build();
	}

	@GET
	@Path("/accounts")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAccounts(@Context HttpServletRequest req) {
		String userName = req.getHeader("iv-user");
		if (userName == null) {
			logger.logp(Level.INFO, CLASS, "getTemplates()", "Remote user was null.");
		}
		logger.logp(Level.INFO, CLASS, "getTemplates()", "Returning templates...");
		Profile profile = (Profile) servletContext.getAttribute(userName);
		return Response.ok(profile.getTemplates()).build();
	}

	@POST
	@Path("/accounts")
	@Consumes(MediaType.APPLICATION_JSON)
	public Response addAccount(@Context HttpServletRequest req, BankAccount a) {
		String userName = req.getHeader("iv-user");
		if (userName == null) {
			logger.logp(Level.INFO, CLASS, "addAccount()", "Remote user was null.");
		}
		logger.logp(Level.INFO, CLASS, "addAccount()", "Adding account...");
		Profile profile = (Profile) servletContext.getAttribute(userName);
		profile.getBankAccounts().add(
				new BankAccount(a.getName(), a.getAccountNumber(), a.getCardNumber(), a.getBalance(), a.getCurrency()));
		return Response.ok().build();
	}

	@DELETE
	@Path("/accounts/{num}")
	@Consumes(MediaType.APPLICATION_JSON)
	public Response deleteAccount(@Context HttpServletRequest req, @PathParam("num") String num) {
		String userName = req.getHeader("iv-user");
		if (userName == null) {
			logger.logp(Level.INFO, CLASS, "deleteAccount()", "Remote user was null.");
		}
		logger.logp(Level.INFO, CLASS, "deleteAccount()", "Removing account...");
		Profile profile = (Profile) servletContext.getAttribute(userName);
		boolean result = profile.getBankAccounts().removeIf(bankAccount -> bankAccount.getAccountNumber().equals(num));
		logger.logp(Level.INFO, CLASS, "deleteAccount()", "Elements were removed: " + result);
		return Response.ok().build();
	}

	@GET
	@Path("/sample")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSampleProfile(@Context HttpServletRequest req) {
		ArrayList<BankAccount> accounts = new ArrayList<>();
		accounts.add(new BankAccount("First", "1111-2222-3333", "4444 3333 2222", 543.34, "EUR"));
		accounts.add(new BankAccount("Second", "4444-3333-2222", "1233 5432 5473", 123, "USD"));
		ArrayList<Template> templates = new ArrayList<>();
		templates.add(new Template("test1", "4214-4124-4322"));
		templates.add(new Template("test2", "4214-4124-4322"));
		Profile profile = new Profile("Vincent Vega", "1965. 12. 22.", "+123 456 789",
				"2760 Fletcher Drive, Los Angeles, CA", accounts, templates);
		logger.logp(Level.INFO, CLASS, "getSampleProfile()", "Returning sample profile...");
		return Response.ok(profile).build();
	}

	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	public Response setProfile(@Context HttpServletRequest req, Profile p) {
		String userName = req.getHeader("iv-user");
		if (userName == null) {
			logger.logp(Level.INFO, CLASS, "setProfile()", "Remote user was null.");
		}
		logger.logp(Level.INFO, CLASS, "setProfile()", "Inserting profile...");
		servletContext.setAttribute(userName, p);
		return Response.ok().build();
	}

	@PUT
	@Consumes(MediaType.APPLICATION_JSON)
	public Response updateProfile(@Context HttpServletRequest req, Profile p) {
		String userName = req.getHeader("iv-user");
		if (userName == null) {
			logger.logp(Level.INFO, CLASS, "updateProfile()", "Remote user was null.");
		}
		Profile profile = (Profile) servletContext.getAttribute(userName);
		if (profile != null) {
			profile.setAddress(p.getAddress());
			profile.setBirthDate(p.getBirthDate());
			profile.setFullName(p.getFullName());
			profile.setPhone(p.getPhone());
			servletContext.setAttribute(userName, profile);
			logger.logp(Level.INFO, CLASS, "updateProfile()", "Profile updated.");
			return Response.ok().build();
		} else {
			logger.logp(Level.INFO, CLASS, "updateProfile()", "Couldn't find profile for user.");
			return Response.status(Status.NOT_FOUND).build();
		}

	}

	@GET
	@Produces(MediaType.TEXT_PLAIN)
	@Path("/test")
	public Response test() {
		return Response.ok("Hello from profile REST service!").build();
	}
}

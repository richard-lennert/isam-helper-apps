/*
 * Copyright (c) 2026 Richard Lennert
 * SPDX-License-Identifier: MIT
 */

package dev.rlennert.syslogproxy;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

import com.cloudbees.syslog.Facility;
import com.cloudbees.syslog.MessageFormat;
import com.cloudbees.syslog.Severity;
import com.cloudbees.syslog.sender.TcpSyslogMessageSender;

@Path("")
public class SyslogProxy {

	private Logger logger = Logger.getLogger("SyslogProxy");
	private static String CLASS = SyslogProxy.class.getSimpleName();
	
	private static final String SIEM_HOST = "siem.test.local";

	private void pushToSiem(String message) throws IOException {

		TcpSyslogMessageSender messageSender = null;

		try {
			messageSender = new TcpSyslogMessageSender();
			messageSender.setDefaultMessageHostname("source.test.local");
			messageSender.setDefaultAppName("SyslogProxy");
			messageSender.setDefaultFacility(Facility.AUTHPRIV);
			messageSender.setDefaultSeverity(Severity.WARNING);
			messageSender.setSyslogServerHostname(SIEM_HOST);
			messageSender.setSyslogServerPort(514);
			messageSender.setMessageFormat(MessageFormat.RFC_3164);
			messageSender.setSsl(false);
			messageSender.sendMessage(message);
		} catch (Exception e) {
			throw e;
		} finally {
			messageSender.close();
		}
	}

	@Path("/ping")
	@GET
	public Response ping() {
		return Response.ok("You pinged the SyslogProxy service. We're here.").build();
	}

	@Path("/sendmessageFormencoded")
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	public Response proxySyslogMessage(@FormParam("message") String message) {
		logger.logp(Level.INFO, CLASS, "proxySyslogMessage()", "New message received: " + message);
		try {
			pushToSiem(message);
			return Response.status(Status.OK).build();
		} catch (Exception e) {
			e.printStackTrace();
			return Response.status(Status.INTERNAL_SERVER_ERROR).entity(e).build();
		}
	}
}

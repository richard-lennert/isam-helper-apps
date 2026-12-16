/*
 * Copyright (c) 2026 Richard Lennert
 * SPDX-License-Identifier: MIT
 */

package dev.rlennert.dumpster;

import java.io.PrintWriter;
import java.util.Collections;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class Dumpster extends HttpServlet {

	private static final long serialVersionUID = 380361969051414124L;

	private Logger logger = Logger.getLogger("Dumpster");
	private static String CLASS = Dumpster.class.getSimpleName();

	private void processResponse(HttpServletRequest request, HttpServletResponse response) {
		response.setContentType("text/plain");

		try (PrintWriter pw = response.getWriter()) {

			String method = request.getMethod();

			pw.append("This is the Dumpster servlet.\nYou sent a " + method + ".\n\nQuery Params:\n");
			logger.logp(Level.INFO, CLASS, "processResponse()", "This is the Dumpster servlet.\nReceived a " + method + ".\n\nQuery Params:");

			Map<String, String[]> params = request.getParameterMap();
			if (params.size() > 0) {
				for (String key : params.keySet()) {
					pw.append(key + " : " + String.join(",", params.get(key)) + "\n");
					logger.logp(Level.INFO, CLASS, "processResponse()", key + " : " + String.join(",", params.get(key)));
				}
			}
			
			pw.append("\nBody\n");
			pw.append(request.getReader().lines().collect(Collectors.joining()) + "\n");
			logger.logp(Level.INFO, CLASS, "processResponse()", request.getReader().lines().collect(Collectors.joining()));

			pw.append("\nHeaders\n");
			logger.logp(Level.INFO, CLASS, "processResponse()", "\nHeaders");
			for (String headerName : Collections.list(request.getHeaderNames())) {
				pw.append(headerName + " : " + request.getHeader(headerName) + "\n");
				logger.logp(Level.INFO, CLASS, "processResponse()", headerName + " : " + request.getHeader(headerName));
			}

			pw.append("\nCookies\n");
			logger.logp(Level.INFO, CLASS, "processResponse()", "\nCookies");
			Cookie[] cookies = request.getCookies();
			if (cookies != null) {
				for (Cookie c : cookies) {
					pw.append(c.getName() + " : " + c.getValue() + "\tPath: " + c.getPath() + "\tSecure: "
							+ c.getSecure() + "\n");
					logger.logp(Level.INFO, CLASS, "processResponse()", c.getName() + " : " + c.getValue() + "\tPath: "
							+ c.getPath() + "\tSecure: " + c.getSecure());
				}
			}
			pw.append("\n");

			response.setStatus(HttpServletResponse.SC_OK);

		} catch (Exception e) {
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			logger.logp(Level.SEVERE, CLASS, "doGet()", e.getMessage());
		}

	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response) {
		logger.logp(Level.INFO, CLASS, "doGet()", "Processing " + request.getMethod() + " request...");
		processResponse(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) {
		logger.logp(Level.INFO, CLASS, "doPost()", "Processing " + request.getMethod() + " request...");
		processResponse(request, response);
	}

	protected void doPut(HttpServletRequest request, HttpServletResponse response) {
		logger.logp(Level.INFO, CLASS, "doPut()", "Processing " + request.getMethod() + " request...");
		processResponse(request, response);
	}

	protected void doDelete(HttpServletRequest request, HttpServletResponse response) {
		logger.logp(Level.INFO, CLASS, "doDelete()", "Processing " + request.getMethod() + " request...");
		processResponse(request, response);
	}
	
	protected void doOptions(HttpServletRequest request, HttpServletResponse response) {
		logger.logp(Level.INFO, CLASS, "doOptions()", "Processing " + request.getMethod() + " request...");
		processResponse(request, response);
	}
	
	protected void doHead(HttpServletRequest request, HttpServletResponse response) {
		logger.logp(Level.INFO, CLASS, "doHead()", "Processing " + request.getMethod() + " request...");
		processResponse(request, response);
	}
	
	protected void doPatch(HttpServletRequest request, HttpServletResponse response) {
		logger.logp(Level.INFO, CLASS, "doPatch()", "Processing " + request.getMethod() + " request...");
		processResponse(request, response);
	}
	
	protected void doTrace(HttpServletRequest request, HttpServletResponse response) {
		logger.logp(Level.INFO, CLASS, "doTrace()", "Processing " + request.getMethod() + " request...");
		processResponse(request, response);
	}

}

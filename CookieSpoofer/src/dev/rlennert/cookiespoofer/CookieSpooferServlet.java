/*
 * Copyright (c) 2026 Richard Lennert
 * SPDX-License-Identifier: MIT
 */

package dev.rlennert.cookiespoofer;

import java.io.IOException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(description = "CookieSpooferServlet", urlPatterns = { "/spoof" })
public class CookieSpooferServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private static final String CLASS = CookieSpooferServlet.class.getSimpleName();

	private Logger logger = Logger.getLogger("CookieSpoofer");

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		
		logger.logp(Level.INFO, CLASS, "doGet()", "CookieSpoofer called");

		Map<String, String[]> params = request.getParameterMap();
		for (String key : params.keySet()) {
			logger.logp(Level.INFO, CLASS, "doGet()", key + " : " + String.join(",", params.get(key)));
			Cookie cookie = new Cookie(key, params.get(key)[0]);
			cookie.setHttpOnly(true);
			cookie.setPath("/");
			cookie.setSecure(true);
			cookie.setMaxAge(-1);
			response.addCookie(cookie);
		}
		response.setStatus(HttpServletResponse.SC_OK);
	}
}

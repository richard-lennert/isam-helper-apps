/*
 * Copyright (c) 2026 Richard Lennert
 * SPDX-License-Identifier: MIT
 */

package dev.rlennert.wassamlredirector;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "Redirect", urlPatterns = { "/redirect" })
public class SAMLRedirector extends HttpServlet {

	private static final long serialVersionUID = 5320131756009587097L;

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		Cookie[] cookies = request.getCookies();
		if (cookies != null) {
			for (Cookie c : cookies) {
				if ("WasSamlSpReqUrl".equals(c.getName())) {
					response.sendRedirect(c.getValue());
					return;
				}
			}
		}
		response.sendError(HttpServletResponse.SC_BAD_REQUEST, "WasSamlSpReqUrl cookie missing from request.");
	}

}

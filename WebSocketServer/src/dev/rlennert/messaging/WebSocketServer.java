/*
 * Copyright (c) 2026 Richard Lennert
 * SPDX-License-Identifier: MIT
 */

package dev.rlennert.messaging;

import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.server.ServerEndpoint;

@ServerEndpoint("/ws")
public class WebSocketServer {

	private Logger logger = Logger.getLogger("WebSocketServer");
	private static String CLASS = WebSocketServer.class.getSimpleName();

	@OnOpen
	public void onOpen() {
		logger.logp(Level.INFO, CLASS, "onOpen()", "WebSocket opened.");
	}

	@OnClose
	public void onClose() {
		logger.logp(Level.INFO, CLASS, "onClose()", "WebSocket closed.");
	}

	@OnMessage
	public String onMessage(String message) {
		logger.logp(Level.INFO, CLASS, "onMessage()", "WebSocket message received.");
		logger.logp(Level.INFO, CLASS, "onMessage()", message);
		return message + " - turned around";
	}

	@OnError
	public void onError(Throwable e) {
		logger.logp(Level.INFO, CLASS, "onError()", "WebSocket error.");
		e.printStackTrace();
	}
}

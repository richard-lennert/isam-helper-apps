/*
* Copyright (c) 2026 Richard Lennert
* SPDX-License-Identifier: MIT
*/

var echoText = document.getElementById("echoText");
var message = document.getElementById("message");
var webSocket = null;

function wsOpenConnection() {
	webSocket = new WebSocket("wss://" + window.location.host + "/WebSocketServer/ws");
	webSocket.onopen = function(message) {
		wsOpen(message);
	};
	webSocket.onmessage = function(message) {
		wsGetMessage(message);
	};
	webSocket.onclose = function(message) {
		wsClose(message);
	};
	webSocket.onerror = function(message) {
		wsError(message);
	};
}

function wsOpen(message) {
	echoText.value += "Connected.\n";
}
function wsSendMessage() {
	webSocket.send(message.value);
	echoText.value += "Message sent to the server: " + message.value + "\n";
	message.value = "";
}
function wsCloseConnection() {
	webSocket.close();
}
function wsGetMessage(message) {
	echoText.value += "Message received from to the server: " + message.data + "\n";
}
function wsClose(message) {
	echoText.value += "Disconnected.\n";
}

function wsError(message) {
	echoText.value += "Error: " + message + "\n";
}

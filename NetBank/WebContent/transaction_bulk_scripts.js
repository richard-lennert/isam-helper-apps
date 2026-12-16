/*
* Copyright (c) 2026 Richard Lennert
* SPDX-License-Identifier: MIT
*/

"use strict";

var transferEndpoint = "/NetBank/rest/transferBulk";
var hashEndpoint = "/NetBank/rest/hash";
var profileEndpoint = "/NetBank/rest/welcome";

// follow, error, manual
var redirect = 'follow';

var profile = {};
var transaction = {};
var bulk = {};
bulk.transactions = [];

var mmfaTransactionId;
var mmfaUrl;
var mmfaUrl2;

function pushTransaction(){
	var newTransaction = {};
	newTransaction.to = transaction.to;
	newTransaction.from = transaction.from;
	newTransaction.amount = transaction.amount;
	newTransaction.currency = transaction.currency;
	newTransaction.templateName = transaction.templateName;
	newTransaction.actionId = transaction.actionId;
	bulk.transactions.push(newTransaction);
}

function dateFormat(millis) {
	var d = new Date(millis);
	return "today at " + d.getHours() + ":" + d.getMinutes();
}

function getProfile() {
	fetch(profileEndpoint, {
		credentials : 'include',
		redirect : redirect
	}).then(function(response) {
		console.log("response code: " + response.status);
		if (response.ok) {
			return response.json();
		} else {
			console.log("Fetch not okay.");
		}
	}).then(function(json) {
		profile = json;
		loadFromSelect();
		loadToSelect();
	});
}

function post(path) {
	var headers = new Headers();
	headers.set("Accept", "application/json");
	headers.set("content-type", "application/json");

	console.log("transaction object:");
	console.log(transaction);

	fetch(path, {
		method : "POST",
		body : JSON.stringify(bulk),
		credentials : 'include',
		headers : headers,
		redirect : redirect
	}).then(function(response) {
		var ret = null;
		if (response.ok) {
			console.log("response code: " + response.status);
			ret = response.json();
		} else {
			console.log("Fetch not okay.");
			console.log(response.status);
			$("#footer_fail").text("Transfer Failed!").fadeIn();
			setTimeout(function() {
				$("#footer_fail").fadeOut();
			}, 10000);
		}
		return ret;
	}).then(
			function(json) {
				console.log("POST response json");
				console.log(json);
				if (!!json) {
					if (!!json.location) {
						console.log(json);
						if (json.mmfaDevices.length == 0) {
							$("#device_select_modal").modal('show');
							$("#deviceSelectDiv").text("You have no registered devices!");
							$("#submitButton").hide();
							$("#deviceSelect").hide();
						} else if (json.mmfaDevices.length == 1) {
							$("#device_select_modal").modal('show');
							$("#deviceSelectDiv").text("Check your device.");
							$("#submitButton").hide();
							$("#deviceSelect").hide();
							postDevice(json.location, json.mmfaDevices[0]["mmfa.user.device.id"]);
						} else {
							$("#deviceSelectDiv").text("Please select a device:");
							mmfaUrl = json.location;
							$("#device_select_modal").modal('show');
							var dsd = $("#deviceSelect");
							dsd.empty();
							json.mmfaDevices.forEach(function(d) {
								dsd.append('<option value="' + d["mmfa.user.device.id"] + '">'
										+ d["mmfa.user.device.label"] + '</option>');
							});
							$("#submitButton").show();
							$("#deviceSelect").show();
						}
					} else {
						$("#footer_succ h1").text("Transfer Successful!");
						$("#footer_succ h4").text("Finished " + dateFormat(json.timestamp) + ". Your reference number is " + json.reference);
						$("#footer_succ").fadeIn();
						setTimeout(function() {
							$("#footer_succ").fadeOut();
						}, 10000);
					}
				}
			});
}

function postDevice(path, deviceId) {
	console.log("postdevice: " + path + "   " + deviceId);
	var param = {};

	param["mmfa.user.device.id"] = deviceId;
	param["operation"] = "verify";

	var headers = new Headers();
	headers.set("Accept", "application/json");
	headers.set("Content-Type", "application/json");

	fetch(path, {
		method : "POST",
		body : JSON.stringify(param),
		credentials : 'include',
		headers : headers,
		redirect : redirect
	}).then(function(response) {
		console.log(response);
		if (response.ok) {
			console.log("response code: " + response.status);
			return response.json();
		} else {
			console.log("Fetch not okay.");
			console.log(response.status);
			return null;
		}
	}).then(function(json) {
		waitForResult(json);
	});
}

function waitForResult(json) {
	console.log(json);
	
	mmfaTransactionId = json["transactionId"];
	mmfaUrl2 = json["location"];
	//mmfaUrl2 = json["action"];
	
	var wsURL = 'wss://' + location.hostname + (location.port ? ':' + location.port : '') + '/mga/websock/mmfa-wss/'
	          + mmfaTransactionId;

	var retry = 5;
	var socket = new WebSocket(wsURL);

	socket.onopen = function(e) {
		console.log("WS onopen");
		if (e != null && e.type == 'open') {
			var msg = "subscribe";
			e.target.send(msg);
		}
	};

	socket.onmessage = function(e) {
		console.log("WS onmessage");
		console.log(e);
		var msg = JSON.parse(e.data);
		if (msg != null && msg.txnid == mmfaTransactionId) {
			if (msg.status == "pending") {
				// this was the ack from the server that
				// proves our websocket is active
			} else {
				if (msg.status == "success") {
					finishTransaction();
				} else {
					$("#footer_fail").text("Transfer Failed!").fadeIn();
					setTimeout(function() {
						$("#footer_fail").fadeOut();
					}, 10000);
				}
				// close the socket, we're done
				e.target.close();
				$("#device_select_modal").modal('hide');
				// get the browser to pick up the answer
			}
		}
	};

	socket.onclose = function(e) {
		console.log("WS onclose");
		if (e.code == 1006) {
			if (retry > 0) {
				console.log("WS onclose with 1006");
				retry -= 1;
			}
		}
	};
}

function finishTransaction() {
	var headers = new Headers();
	headers.append("Accept", "application/json");
	headers.append("content-type", "application/json");

	fetch(mmfaUrl2, {
		method : "POST",
		credentials : 'include',
		headers : headers,
		body : '{"operation":"verify"}',
		redirect : redirect
	}).then(function(response) {
		console.log("finishTransaction response code: " + response.status);
		console.log(response);
		if (200 == response.status) {
			return response.json();
		} else if (204 == response.status) {
			return {status:"success"};
		} else {
			console.log("finishTransaction Fetch not okay.");
		}
	}).then(
			function(json) {
				if(json.status == "success"){
					rePost();
				} else {
					$("#footer_fail").text("Transfer Failed!").fadeIn();
					setTimeout(function() {
						$("#footer_fail").fadeOut();
					}, 10000);
				}
			});
}

function rePost(){
	var headers = new Headers();
	headers.append("Accept", "application/json");
	headers.append("content-type", "application/json");
	
	fetch(transferEndpoint, {
		method : "POST",
		credentials : 'include',
		headers : headers,
		body : JSON.stringify(bulk),
		redirect : redirect
	}).then(function(response) {
		console.log("finishTransaction response code: " + response.status);
		console.log(response);
		if (response.ok) {
			return response.json();
		} else {
			console.log("finishTransaction Fetch not okay.");
			$("#footer_fail").text("Transfer Failed!").fadeIn();
			setTimeout(function() {
				$("#footer_fail").fadeOut();
			}, 10000);
		}
	}).then(
			function(json) {
				$("#footer_succ h1").text("Transfer Successful!");
				$("#footer_succ h4").text("Finished " + dateFormat(json.timestamp) + ". Your reference number is " + json.reference);
				$("#footer_succ").fadeIn();
				setTimeout(function() {
					$("#footer_succ").fadeOut();
				}, 10000);

			});
}

function getHash(){
	var headers = new Headers();
	headers.append("Accept", "application/json");
	headers.append("content-type", "application/json");
	
	fetch(hashEndpoint, {
		method : "POST",
		credentials : 'include',
		headers : headers,
		body : JSON.stringify(bulk),
		redirect : redirect
	}).then(function(response) {
		console.log("getHash response code: " + response.status);
		console.log(response);
		if (response.ok) {
			return response.json();
		} else {
			console.log("finishTransaction Fetch not okay.");
			$("#footer_fail").text("Transfer Failed!").fadeIn();
			setTimeout(function() {
				$("#footer_fail").fadeOut();
			}, 10000);
		}
	}).then(function(json) {
				console.log("getHash done:");
				console.log(json);
				bulk = json;
				post(transferEndpoint);
	});
}

function loadFromSelect() {
	var select = $("#fromSelect");
	profile.bankAccounts.forEach(function(a) {
		select.append('<option value="' + a.accountNumber + '" data-currency="' + a.currency + '">' + a.name + " ["
				+ a.accountNumber + "]" + '</option>');
	});
	if (profile.bankAccounts.length > 0) {
		select.val(profile.bankAccounts[0].accountNumber);
	}
	select.trigger("change");
}

function loadToSelect() {
	var select = $("#toSelect");
	var templates = profile.templates;
	select.append('<option value="custom">Custom</option>');
	templates.forEach(function(a) {
		select.append('<option value="' + a.accountNumber + '">' + a.name + '</option>');
	});
}

$(document).ready(function() {

	$("#footer_succ").hide();
	$("#footer_fail").hide();

	transaction.templateName = "Custom";

	$("#transferBtn").click(function() {
		bulk.bulkTimestamp = (new Date()).getTime();
		bulk.bulkHash = "";
		getHash();
	});

	$("#fromSelect").change(function() {
		var curr = $('option:selected', this).attr('data-currency');
		transaction.from = $("#fromSelect").val();
		transaction.currency = curr;
		$("#currencySpan").text(curr);
	});

	$("#toSelect").change(function() {
		var num = $("#toSelect").val();
		var toField = $("#toField");
		transaction.templateName = $('option:selected', this).text();
		if (num == "custom") {
			toField.prop("readonly", false);
		} else {
			toField.prop("readonly", true);
			toField.val(num);
		}
		toField.trigger("keyup");
	});

	$("#toField").keyup(function() {
		transaction.to = $("#toField").val();
	});

	$("#amount").keyup(function() {
		transaction.amount = $("#amount").val();
	});

	$("#submitButton").click(function() {
		postDevice(mmfaUrl, $("#deviceSelect").val());
	});
	
	$("#transferAddBtn").click(function() {
		transaction.actionId = "666";
		$("#transfersTableBody").append('<tr><td>' + transaction.from + '</td><td>' + transaction.to + '</td><td>' + transaction.amount
			+ '</td><td>' + transaction.currency + '</td><td>' + transaction.templateName + '</td></tr>');
		pushTransaction();
	});

	getProfile();
});
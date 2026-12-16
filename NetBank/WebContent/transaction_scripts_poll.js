/*
* Copyright (c) 2026 Richard Lennert
* SPDX-License-Identifier: MIT
*/

"use strict";

var serviceEndpoint = "/NetBank/rest/transferJSON"
var profileEndpoint = "/NetBank/rest/welcome";

// follow, error, manual
var redirect = 'follow';

var profile;
var transaction = {};

var mmfaTransactionId;
var mmfaUrl;
var mmfaUrl2;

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

function post(path, parameters) {
	var headers = new Headers();
	headers.set("Accept", "application/json");
	headers.set("content-type", "application/json");

	console.log("transaction object:");
	console.log(transaction);

	fetch(path, {
		method : "POST",
		body : JSON.stringify(transaction),
		credentials : 'include',
		headers : headers,
		redirect : redirect
	}).then(function(response) {
		console.log(response);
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
						$("#footer_succ h4").text(
								json.amount + " " + json.currency + " from " + json.from + " to " + json.to + " "
										+ dateFormat(json.timestamp) + ". Your reference number is " + json.reference);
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
	mmfaUrl2 = json["location"];
	
	var headers = new Headers();
	headers.set("Accept", "application/json");
	headers.set("Content-Type", "application/json");
	
	fetch(mmfaUrl2, {
		method : "POST",
		credentials : 'include',
		headers : headers,
		body : '{"operation":"verify"}',
		redirect : redirect
	}).then(function(response) {
		console.log("Poll response: ");
		console.log(response);
		if (200 == response.status) {
			return response.json();
		} else if (204 == response.status) {
			return {status:"success"};
		} else {
			return {status:"fail"};
		}
	}).then(
			function(json) {
				console.log(json);
				if(json["status"] == "pending"){
					setTimeout(function () {
						waitForResult(json);
					}, 2000);
				} else if(json["status"] == "success"){
					finishTransaction();
				} else if(json["status"] == "fail"){
					$("#device_select_modal").modal('hide');
					$("#footer_fail").text("Transfer Failed!").fadeIn();
					setTimeout(function() {
						$("#footer_fail").fadeOut();
					}, 10000);
				}
			});
}

function finishTransaction() {
	var headers = new Headers();
	headers.set("Accept", "application/json");
	headers.set("content-type", "application/json");

	console.log("transaction object:");
	console.log(transaction);
	$("#device_select_modal").modal('hide');

	fetch(serviceEndpoint, {
		method : "POST",
		body : JSON.stringify(transaction),
		credentials : 'include',
		headers : headers,
		redirect : redirect
	}).then(function(response) {
		console.log(response);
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
						$("#footer_succ h4").text(
								json.amount + " " + json.currency + " from " + json.from + " to " + json.to + " "
										+ dateFormat(json.timestamp) + ". Your reference number is " + json.reference);
						$("#footer_succ").fadeIn();
						setTimeout(function() {
							$("#footer_succ").fadeOut();
						}, 10000);
					}
				}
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
		transaction.actionId = '666';
		post(serviceEndpoint, {
			'to' : transaction.to,
			'from' : transaction.from,
			'transaction-amount' : transaction.amount,
			'currency' : transaction.currency,
			'templateName' : transaction.templateName,
			'actionId' : transaction.actionId
		});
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

	getProfile();
});
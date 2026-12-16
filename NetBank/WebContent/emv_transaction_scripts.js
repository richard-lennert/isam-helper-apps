/*
* Copyright (c) 2026 Richard Lennert
* SPDX-License-Identifier: MIT
*/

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
	
	fetch(path, {
		method : "POST",
		body : JSON.stringify(transaction),
		headers : headers,
		credentials : 'include',
		redirect : redirect
	}).then(function(response) {
		console.log(response);
		if(response.status == 204){
			post(serviceEndpoint, {
				'to' : transaction.to,
				'from' : transaction.from,
				'transaction-amount' : transaction.amount,
				'currency' : transaction.currency,
				'templateName' : transaction.templateName,
				'emvotp' : transaction.emvotp,
				'actionId' : '666'
			});
		} else if(response.headers.get("content-type") == "application/json"){
			return response.json();
		} else {
			$("#footer_fail").text("Transfer Failed!").fadeIn();
			setTimeout(function() {
				$("#footer_fail").fadeOut();
			}, 10000);
		}
	}).then(function(json) {
		if(!!json.location){
			$("#footer_fail").text("Transfer Failed!").fadeIn();
			setTimeout(function() {
				$("#footer_fail").fadeOut();
			}, 10000);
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
	$("#emvRow").hide();

	transaction.templateName = "Custom";

	$("#transferBtn").click(function() {
		transaction.actionId = '666';
		post(serviceEndpoint, {
			'to' : transaction.to,
			'from' : transaction.from,
			'transaction-amount' : transaction.amount,
			'currency' : transaction.currency,
			'templateName' : transaction.templateName,
			'emvotp' : transaction.emvotp,
			'actionId' : '666'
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
		if(transaction.amount > 100){
			$("#emvRow").fadeIn();
		} else {
			$("#emvRow").fadeOut();
		}
	});

	$("#emvField").keyup(function() {
		transaction.emvotp = $("#emvField").val();
	});

	$("#submitButton").click(function() {
		postDevice(mmfaUrl, $("#deviceSelect").val());
	});

	getProfile();
});
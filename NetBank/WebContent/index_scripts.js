/*
* Copyright (c) 2026 Richard Lennert
* SPDX-License-Identifier: MIT
*/

var profileEndpoint = "/NetBank/rest/welcome";

var profile = null;

function getProfile() {
	fetch(profileEndpoint, {
		credentials : 'include',
		redirect : 'manual'
	}).then(function(response) {
		console.log("response code: " + response.status);
		if (response.ok) {
			return response.json();
		} else {
			console.log("Fetch not okay.");
		}
	}).then(function(json) {
		console.log(json);
		profile = json;
		displayProfile(json);
	});
}

function displayProfile(p) {
	$("#username").text(p.fullName);

	var accountsTableBody = $("#accountsTableBody");
	accountsTableBody.empty();

	p.bankAccounts.forEach(function(a) {
		accountsTableBody.append('<tr><td>' + a.name + '</td><td>' + a.accountNumber + '</td><td>' + a.cardNumber
				+ '</td><td>' + a.balance + '</td><td>' + a.currency + '</td></tr>');
	});

}

$(document).ready(function() {
	getProfile();
});
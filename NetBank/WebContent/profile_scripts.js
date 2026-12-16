/*
* Copyright (c) 2026 Richard Lennert
* SPDX-License-Identifier: MIT
*/

var profileEndpoint = "/NetBank/rest/profile";
var templatesEndpoint = "/NetBank/rest/profile/templates";
var accountsEndpoint = "/NetBank/rest/profile/accounts";

var profile = null;

var headers = new Headers();

function addTemplate() {
    var template = {};
    template.templateID = "";
    template.name = $("#templateName").val();
    template.accountNumber = $("#templateNumber").val();
    fetch(templatesEndpoint, {
        method: "POST",
        body: JSON.stringify(template),
        credentials: 'include',
        redirect: 'manual',
        headers: headers
    }).then(function(response) {
        console.log("response code: " + response.status);
        if (response.ok) {
            $("#footer_succ").text("Template Added Successfully!").fadeIn();
            getProfile();
            setTimeout(function() {
                $("#footer_succ").fadeOut();
            }, 3000);
        } else {
            $("#footer_fail").text("Template Addition Failed!").fadeIn();
            setTimeout(function() {
                $("#footer_fail").fadeOut();
            }, 3000);
            console.log("Fetch PUT not okay.");
        }
    });
}

function templateDeleteBtnClick(t) {
    var path = templatesEndpoint + "/" + $(t).data('trid');
    fetch(path, {
        method: "DELETE",
        credentials: 'include',
        redirect: 'manual',
        headers: headers
    }).then(function(response) {
        console.log("response code: " + response.status);
        if (response.ok) {
            $("#footer_succ").text("Template removed successfully!").fadeIn();
            getProfile();
            setTimeout(function() {
                $("#footer_succ").fadeOut();
            }, 3000);
        } else {
            $("#footer_fail").text("Template remove failed!").fadeIn();
            setTimeout(function() {
                $("#footer_fail").fadeOut();
            }, 3000);
            console.log("Fetch DELETE not okay.");
        }
    });
}

function addAccount() {
    var account = {};
    account.balance = 0;
	account.cardNumber = $("#accountCardNumber").val();
    account.name = $("#accountName").val();
    account.accountNumber = $("#accountNumber").val();
	account.currency = $("#accountCurrency").val();
    fetch(accountsEndpoint, {
        method: "POST",
        body: JSON.stringify(account),
        credentials: 'include',
        redirect: 'manual',
        headers: headers
    }).then(function(response) {
        console.log("response code: " + response.status);
        if (response.ok) {
            $("#footer_succ").text("Account Added Successfully!").fadeIn();
            getProfile();
            setTimeout(function() {
                $("#footer_succ").fadeOut();
            }, 3000);
        } else {
            $("#footer_fail").text("Account Addition Failed!").fadeIn();
            setTimeout(function() {
                $("#footer_fail").fadeOut();
            }, 3000);
            console.log("Fetch PUT not okay.");
        }
    });
}

function accountDeleteBtnClick(a) {
    var path = accountsEndpoint + "/" + $(a).data('anum');
    fetch(path, {
        method: "DELETE",
        credentials: 'include',
        redirect: 'manual',
        headers: headers
    }).then(function(response) {
        console.log("response code: " + response.status);
        if (response.ok) {
            $("#footer_succ").text("Account removed successfully!").fadeIn();
            getProfile();
            setTimeout(function() {
                $("#footer_succ").fadeOut();
            }, 3000);
        } else {
            $("#footer_fail").text("Account remove failed!").fadeIn();
            setTimeout(function() {
                $("#footer_fail").fadeOut();
            }, 3000);
            console.log("Fetch DELETE not okay.");
        }
    });
}

function setProfile() {
    console.log(profile);
    fetch(profileEndpoint, {
        method: "POST",
        body: JSON.stringify(profile),
        credentials: 'include',
        redirect: 'manual',
        headers: headers
    }).then(function(response) {
        console.log("response code: " + response.status);
        if (response.ok) {
            $("#footer_succ").text("Profile Updated Successfully!").fadeIn();
            setTimeout(function() {
                $("#footer_succ").fadeOut();
            }, 3000);
        } else {
            $("#footer_fail").text("Profile Update Failed!").fadeIn();
            setTimeout(function() {
                $("#footer_fail").fadeOut();
            }, 3000);
            console.log("Fetch PUT not okay.");
        }
    });
}

function getProfile() {
    fetch(profileEndpoint, {
        credentials: 'include',
        redirect: 'manual',
        headers: headers
    }).then(function(response) {
        console.log("response code: " + response.status);
        if (response.ok) {
            return response.json();
        } else {
            console.log("Fetch not okay.");
			return null;
        }
    }).then(function(json) {
        console.log(json);
		if (!!json) {
        	profile = json;
		} else {
			profile = {};
			profile.fullName = "";
			profile.birthDate = "";
			profile.phone = "";
			profile.address = "";
			profile.templates = [];
			profile.bankAccounts = [];
		}
        displayProfile(profile);
    });
}

function displayProfile(p) {
    $("#fullName").val(p.fullName);
    $("#birthDate").val(p.birthDate);
    $("#phone").val(p.phone);
    $("#address").val(p.address);

    var accountsTableBody = $("#accountsTableBody");
    accountsTableBody.empty();

    p.bankAccounts.forEach(function(a) {
        accountsTableBody.append('<tr><td>' + a.name + '</td><td>' + a.accountNumber + '</td><td>' + a.cardNumber
            + '</td><td>' + a.balance + '</td><td>' + a.currency
			+ '</td><td><button onclick="accountDeleteBtnClick(this)" data-anum="' + a.accountNumber
			+ '" type="button" class="btn btn-danger">X</button></td></tr>');
    });

    var templatesTableBody = $("#templatesTableBody");
    templatesTableBody.empty();

    p.templates.forEach(function(a) {
        templatesTableBody.append('<tr><td>' + a.name + '</td><td>' + a.accountNumber
            + '</td><td><button onclick="templateDeleteBtnClick(this)" data-trid="' + a.templateID
            + '" type="button" class="btn btn-danger">X</button></td></tr>');
    });
}

$(document).ready(function() {
    $("#footer_succ").hide();
    $("#footer_fail").hide();
    headers.set("Content-Type", "application/json");
    $("#updateBtn").click(function() {
        profile.fullName = $("#fullName").val();
        profile.birthDate = $("#birthDate").val();
        profile.phone = $("#phone").val();
        profile.address = $("#address").val();
        setProfile();
    });
    getProfile();
});
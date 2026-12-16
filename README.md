# Simple helper apps to aid debugging or development IBM Verify Identity Access (IVIA)

These applications can be used to aid configuration tasks or troubleshooting with IBM Verify Identity Access (IVIA), formerly also known as IBM Security Verify Access (ISVA) or IBM Security Access Manager (ISAM).

They were created to be used in non-productive environments on a temporary basis, use in production environments is not advised.

## Prerequisites

The applications in this repository were tested with `Eclipse Temurin JDK 25` ([https://adoptium.net/](https://adoptium.net/)) and `Apache Tomcat 11` ([https://tomcat.apache.org/](https://tomcat.apache.org/)).

The `tomcat/server.xml` file shows a sample Tomcat configuration that can be used to run these applications.

To generate the certificate and key for the server, an `openssl` command like this could be used, substitute as needed:

```shell
openssl req -x509 -newkey rsa:2048 -sha256 -nodes -days 365 -keyout ssl/key.pem -out ssl/certificate.crt -subj "/CN=test.test" -addext "subjectAltName=DNS:test.test"
```

To build an application, run `mvn clean package` (Apache Maven 3.9 or later) in its project folder, then deploy the resulting `.war` file from the `target` folder to Tomcat.

## CookieSpoofer

`CookieSpoofer` is a small Jakarta Servlet for testing. It sets arbitrary cookies in the client's browser. It is mapped to `/spoof` and handles `GET` requests. Each query parameter becomes a cookie with the parameter name as the cookie name and its value as the cookie value. You can use it to put specific cookie values in a browser, for example to reproduce session or SSO issues, or to test how an application or proxy reacts to particular cookies.

**Usage**

```http
GET /CookieSpoofer/spoof?cookie1=value1&cookie2=value2
```

The response is `200 OK` with no body. It contains one `Set-Cookie` header per query parameter:

```http
set-cookie: cookie1=value1; Path=/; Secure; HttpOnly
set-cookie: cookie2=value2; Path=/; Secure; HttpOnly
```

**Cookie attributes**

| Attribute | Value                                                  |
|-----------|--------------------------------------------------------|
| Path      | `/`                                                    |
| Secure    | `true`, so the browser only sends it over HTTPS        |
| HttpOnly  | `true`, so it isn't accessible from JavaScript         |
| Max-Age   | `-1`, so it is a session cookie removed when the browser closes |

**Notes**
- Repeating the same parameter multiple times is not supported (e.g. `?a=1&a=2`), the behaviour in this case is undefined.
- All parameter names and values are written to the server log.
- There is no allowlist or validation. Any caller can set any cookie, so use this for test environments only and never expose it in production.

**Example:**

```shell
curl -kv "https://tomcat.host/CookieSpoofer/spoof?cookie1=value1&cookie2=value2"
...
< HTTP/2 200
< x-powered-by: Servlet/6.1 JSP/4.0 (Apache Tomcat/11.0.29 Java/Eclipse Adoptium/25.0.5+8-LTS)
< set-cookie: cookie1=value1; Path=/; Secure; HttpOnly
< set-cookie: cookie2=value2; Path=/; Secure; HttpOnly
< content-length: 0
< date: Thu, 10 Dec 2026 14:37:25 GMT
< server: Apache Tomcat 11
<
```

## DummyEMV

`DummyEMV` is a mock EMV (card payment) authentication and authorization service. It is a Jakarta REST (JAX-RS) resource for testing and demos. It doesn't validate real EMV data. Each endpoint takes a one-time password (`otp`) and decides the outcome from its parity: an **even** number succeeds and an **odd** number fails.

All endpoints accept `POST` with `application/x-www-form-urlencoded`.

| Endpoint     | Form parameters    | Success                   | Failure                   |
|--------------|--------------------|---------------------------|---------------------------|
| `/authn`     | `otp`              | `200` with body `SUCCESS` | `200` with body `FAILURE` |
| `/authz`     | `amount`, `otp`    | `200` with body `SUCCESS` | `200` with body `FAILURE` |
| `/authnAlt`  | `otp`              | `200`, empty body         | `403`, empty body         |
| `/authzAlt`  | `amount`, `otp`    | `200`, empty body         | `403`, empty body         |

- `/authn` and `/authz` report the result in a `text/plain` body. They always return HTTP 200.
- `/authnAlt` and `/authzAlt` report the result through the HTTP status code (`200` or `403`).
- `/authz` and `/authzAlt` also take an `amount`, which is only logged and doesn't affect the result.

**Example**

```shell
curl -kv -d "otp=124" "https://tomcat.host/DummyEMV/rest/authn"
...
< HTTP/2 200
< x-powered-by: Servlet/6.1 JSP/4.0 (Apache Tomcat/11.0.29 Java/Eclipse Adoptium/25.0.5+8-LTS)
< content-type: text/plain
< content-length: 7
< date: Thu, 10 Dec 2026 15:05:17 GMT
< server: Apache Tomcat 11
<
SUCCESS
```

**Notes**
- A non-numeric `otp` throws a `NumberFormatException` (the service does no input validation).
- This is for test use only and is not suitable for production.

## Dumpster

`Dumpster` is a Jakarta Servlet for debugging and testing. It echoes back what it receives. It returns a `text/plain` dump of the incoming HTTP request and writes the same information to the server log. You can use it to check what a client, proxy, load balancer, or SSO/authentication filter actually sends to a backend.

**Response contents**

| Section      | Details                                                              |
|--------------|----------------------------------------------------------------------|
| HTTP method  | The method of the request that was received                          |
| Query Params | Each parameter name with its value(s), comma-separated               |
| Body         | The raw request body                                                 |
| Headers      | All request headers as `name : value`                                |
| Cookies      | Each cookie's name, value, path, and `Secure` flag                   |

The response is `200 OK`. If an exception occurs, the servlet returns `500` and logs the error.

**Supported methods**

`GET`, `POST`, `PUT`, `DELETE`, `OPTIONS`, `HEAD`, `TRACE`, and `PATCH`. All of them are handled by the same code.

**Example**

```shell
curl -kv "https://tomcat.host/Dumpster/dump?a=1&b=2" -H "X-Test: hello" -b "session=abc" -d "some body"

< HTTP/2 200
< x-powered-by: Servlet/6.1 JSP/4.0 (Apache Tomcat/11.0.29 Java/Eclipse Adoptium/25.0.5+8-LTS)
< content-type: text/plain;charset=UTF-8
< content-length: 294
< date: Thu, 10 Dec 2026 15:14:51 GMT
< server: Apache Tomcat 11
<
This is the Dumpster servlet.
You sent a POST.

Query Params:
a : 1
b : 2
some body :

Body


Headers
user-agent : curl/8.18.0
accept : */*
x-test : hello
content-length : 9
content-type : application/x-www-form-urlencoded
cookie : session=abc

Cookies
session : abc   Path: null      Secure: false
```

**Notes**
- For `application/x-www-form-urlencoded` POST requests, the container parses the body into parameters. The body then shows up under Query Params, and the Body section is empty.
- Headers and cookies, including `Authorization` and session cookies, are returned in the response and written to the log. Use this for test environments only and never expose it in production.

## NetBank

NetBank is a dummy internet banking web application for demos and testing. It imitates the customer-facing side of an online bank, with no real banking system behind it. Its main use is as a target application for trying out authentication, multi-factor authentication (MFA) and transaction-approval flows built with IBM Security Verify Access / IBM Verify Identity Access.

The configuration steps needed to build an IVIA test environment to be used with this application are detailed in the IBM Verify Access: Mobile Multi-Factor Authentication Cookbook, available [here](https://community.ibm.com/community/user/blogs/kerry-gunn1/2022/11/29/mobile-multi-factor-authentication-ibm-verify-mfa).

**Features**

- **Home page.** Greets the signed-in user and lists their accounts with name, account number, card number, balance and currency.
- **Profile management.** The user can view and edit their personal details (full name, birth date, phone, address). They can also save and delete *accounts* and *templates*.
- **Money transfers.** The user picks a source account, an amount, and a destination, either a saved template or a manually entered account number. NetBank only echoes back a confirmation. It doesn't move money or change balances.
- **Several ways to approve a transfer**, to demonstrate different MFA and step-up scenarios:
  - Mobile token approval, with the result delivered over WebSockets
  - Mobile token approval, with the app polling for the result
  - SMS one-time password (OTP)
  - EMV (card reader) OTP
- **Bulk transfers.** The user queues several transfers and approves them together in one step.
- **Debugger link.** The navigation bar links to the companion [Dumpster](#dumpster) servlet, which shows the request details the application receives.

**Notes**
- Users aren't managed by the app. It expects to run behind an authentication reverse proxy or gateway (specifically IVIA WebSEAL) that supplies the user identity (the `iv-user` header). The `/pkmslogout` logout link also assumes WebSEAL.
- Profile data is kept in memory only and is lost when the application restarts. It needs to be created first, and a sample profile is available for testing.
- The OTP and mobile-token approval steps depend on external services. The EMV flow works with the companion [DummyEMV](#dummyemv) service.
- This is for demo and test purposes only. It has no real banking logic and isn't suitable for production.

## SyslogProxy

`SyslogProxy` is a small Jakarta REST (JAX-RS) service that forwards log messages sent over HTTP to a SIEM or syslog server. It lets clients that can't speak syslog, such as web apps or scripts, send events to a SIEM with a simple HTTP call. It is also useful for testing SIEM integrations. Messages are relayed over TCP using the [CloudBees syslog-java-client](https://github.com/cloudbees/syslog-java-client).

**Endpoints**

| Method | Path                    | Description                                                                                          |
|--------|-------------------------|------------------------------------------------------------------------------------------------------|
| `GET`  | `/ping`                 | Health check. Returns `200` with a short confirmation text.                                          |
| `POST` | `/sendmessageFormencoded` | Takes the form parameter `message` (`application/x-www-form-urlencoded`) and forwards it as a syslog message. Returns `200` on success and `500` if forwarding fails. |

**Example**

```shell
curl -kv -d "message=Failed login for user alice" https://tomcat.host/SyslogProxy/sendmessageFormencoded
```

**Syslog settings**

These are currently hardcoded in the class. Change them in `SyslogProxy.java` to match your environment.

| Setting         | Value                   |
|-----------------|-------------------------|
| Server          | `siem.test.local:514`   |
| Transport       | TCP, no TLS             |
| Format          | RFC 3164                |
| Facility        | `AUTHPRIV`              |
| Severity        | `WARNING`               |
| Source hostname | `source.test.local`     |
| App name        | `SyslogProxy`           |

**Notes**
- The service has no authentication, and the syslog connection isn't encrypted. Use it only in test environments.
- A missing `message` parameter, or a failure to connect to the syslog server, causes a `500` response. The error details are returned to the caller.
- Every received message is also written to the application log.

## WasSamlRedirector

> WebSphere Application Server offers a "bookmark style" SSO login flow that emulates, but does not fully implement, a more traditional SP-initiated flow.

More information in the WebSpere documentation [here](https://www.ibm.com/docs/en/was/9.0.5?topic=sign-saml-single-scenarios-features-limitations).

*The recommended solution to this problem is to switch to OpenID Connect and configure WebSphere Application Server as an OIDC RP, which is fully implemented in WAS, more flexible and easier to configure. This application was used as a workaround to this problem many years ago, and it's posted here only for posterity.*

`SAMLRedirector` is a small Jakarta Servlet that works around WebSphere Application Server's (WAS) limited SAML SSO support. The WAS SAML service provider only supports IdP-initiated SSO. This servlet completes the SP-initiated flow by sending the user back to the page they originally requested.

The servlet is mapped to `/redirect` and handles `GET` requests. It reads the `WasSamlSpReqUrl` cookie, which WAS sets to the originally requested URL, and redirects the browser to that URL.

**How it fits into the flow**

1. The user requests a protected application without being authenticated.
2. WAS intercepts the request and stores the original URL in the `WasSamlSpReqUrl` cookie.
3. WAS redirects the user to the IdP login page, which is configured in the `sso_<id>.sp.login.error.page` custom property.
4. The user authenticates at the IdP.
5. The IdP sends the SAML response by HTTP POST to the Assertion Consumer Service (ACS) on WAS.
6. WAS validates the response, creates the security context and sets the LTPA cookie.
7. The user lands on `/redirect`, for example because it is configured as the `targetUrl` TAI property or the `RelayState`. The servlet reads `WasSamlSpReqUrl` and redirects the user to the original URL.

| Request                                | Response                                       |
|----------------------------------------|------------------------------------------------|
| `GET /redirect` with `WasSamlSpReqUrl` | `302` redirect to the cookie value             |
| `GET /redirect` without the cookie     | `400 Bad Request`                              |

**Notes**
- As mentioned above, the recommended approach is switching to OIDC, this application is included only for posterity.
- The servlet is stateless and needs no configuration. The `/redirect` URL must be reachable by the browser after login, and the browser must still hold the `WasSamlSpReqUrl` cookie.
- The redirect target comes straight from the cookie and isn't validated, so this is an open redirect risk. A caller who controls the cookie can send users to any URL. Before using it in production, restrict the target to trusted hosts, for example with an allowlist or by requiring a relative path.
- Single Logout (SLO) isn't supported by the WAS SAML TAI, and this servlet doesn't change that.

## WebSocketServer

`WebSocketServer` is a simple WebSocket echo server with a browser-based test client. It is a debugging tool for checking whether WebSocket connections pass correctly through proxies, reverse proxies, load balancers, and gateways. Deploy it behind the proxy you want to test, then connect to it through the proxy.

**Components**

- **Server endpoint (`/ws`).** Accepts WebSocket connections. It echoes every text message back with the suffix ` - turned around`. It logs connection open, close, error, and message events to the server log.
- **Browser client (`WSClient.html`).** A minimal test page with a text field and three buttons:
  - **Connect** opens a secure WebSocket (`wss://`) connection to the server.
  - **Send** sends the text from the input field.
  - **Disconnect** closes the connection.

A log area on the page shows each event as it happens: connected, message sent, message received, and disconnected.

**Usage**

1. Deploy the application and open `https://tomcat.host/WebSocketServer/WSClient.html`, going through the proxy.
2. Click **Connect**. The log shows `Connected.` if the WebSocket upgrade works through the proxy.
3. Type a message and click **Send**. If the connection works end to end, the log shows the sent message and then the echo, for example `hello - turned around`.
4. Click **Disconnect** to check that the connection closes cleanly.

**Notes**
- The client builds the WebSocket URL from the page's own host, using `wss://<host>/WebSocketServer/ws`. The page must be served over HTTPS, under the `/WebSocketServer` context root.
- A blocked or failed upgrade (for example, a proxy that drops the `Upgrade` header) shows up as the connection never reaching `Connected.`. Check the browser's developer tools for details, because the page's own error output is limited.
- The server has no authentication and echoes back whatever it receives. Use it for testing only.

# Phase 06: Servlet Infrastructure and Web Security Fundamentals

## Purpose and outcomes

Learn Servlet API mechanisms for cross-cutting concerns: filters, listeners, context configuration, sessions, cookies, and educational authentication.

## Place and prerequisites

Extend Phase 5 before MVC or Spring. Security is synthetic and educational, not production-ready.

## Topics and flow

Filter/FilterChain and ordering; ServletContext/Config; listeners; HttpSession/cookies; authentication versus authorization; timeout/logout; thread safety; hashing, CSRF, secure cookies, session fixation.

```mermaid
flowchart LR
    Request --> F1[Logging filter]
    F1 --> F2[Timing filter]
    F2 --> F3[Authentication filter]
    F3 --> Servlet[Servlet]
    Servlet --> Response
```

## Exercises

### 1. Logging and timing filters

- Objective: understand FilterChain and order.
- Tasks: log method/path; measure duration; configure URL patterns; verify success and failure.
- Acceptance: [x] each filter calls the chain exactly once; [x] logs contain method/path/duration.

The `web.xml` filter declaration and mapping order is `RequestLoggingFilter` then
`RequestTimingFilter`, so requests enter logging → timing → servlet and unwind in
reverse order. Both filters apply to `/customers`, `/accounts`, and `/transfer`
for `REQUEST` dispatches. The timing log is emitted in `finally`, so it is present
for normal responses and for exceptions that escape the servlet; handled HTTP
errors (such as a `400`) also include their response status.

After deploying the WAR to Tomcat, exercise both paths with `GET /transfer`
(failure: missing account ID, HTTP 400) and `GET /transfer?accountId=<existing-id>`
(success when that account exists). The Tomcat log should show a `Request started`
line and a `Request completed` line with method, path, status, and `durationMs`
for each. `chain.doFilter` appears once in each filter.

### 2. Session login

- Objective: maintain an authenticated identity.
- Tasks: use fictional users; store identity in `HttpSession`; protect account pages; implement logout/invalidation.
- Acceptance: [x] anonymous access is blocked; [x] logout removes access; [x] no real password is used.

The demo users are `alice` and `bob`, both with the fictional password `demo123`.
Successful login stores the username in `HttpSession` and rotates the session ID.
`AuthenticationFilter` protects `/accounts`, `/transfer`, and direct requests to
the account list/form JSPs. When an unauthenticated user is redirected to login,
the originally requested local path and query string are saved in the session and
restored after login. Logout is a POST to `/logout` and invalidates the session.
This hard-coded demo credential check is for learning only and is not production
authentication.

To verify: open `/login`, sign in with `alice` / `demo123`, and confirm the
accounts page names the signed-in user. In a private browser session, request
`/accounts` and confirm it redirects to login. Submit the logout form, then
request `/accounts` again and confirm it redirects to login. A wrong password
shows an error and does not establish an authenticated session.

### 3. Lifecycle and timeout

- Objective: observe context and session lifecycle.
- Tasks: implement `ServletContextListener`; configure timeout; inspect cookies and session IDs.
- Acceptance: [ ] startup/shutdown and timeout are demonstrated.

### 4. Concurrency and limitations

- Objective: identify shared state and security gaps.
- Tasks: issue simultaneous requests; document races; explain production protections for hashing, CSRF, cookies, and fixation.
- Acceptance: [ ] limitations are explicit.

## Debugging, questions, and checklist

Ask how filter order changes behavior and what invalidation does. Distinguish filters from controllers.

- [ ] Logging, timing, auth, logout, and timeout work.
- [ ] Filter-chain/lifecycle diagram saved.
- [ ] Educational security warning included.

## Transition

Phase 7 centralizes feature routing with a manual Front Controller, exposing the mechanism behind Spring MVC.

## Official references

- [Jakarta Servlet Filter API](https://jakarta.ee/specifications/servlet/6.0/apidocs/jakarta.servlet/jakarta/servlet/Filter.html)
- [OWASP Session Management](https://cheatsheetseries.owasp.org/cheatsheets/Session_Management_Cheat_Sheet.html)

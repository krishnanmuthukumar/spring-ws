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

`ApplicationLifecycleListener` logs context startup and shutdown; `SessionLifecycleListener`
logs session creation and destruction (both explicit logout and container expiration).
The deployment descriptor sets the inactive session timeout to one minute. Visit
`/lifecycle` to create a session and inspect its ID, the incoming `JSESSIONID` cookie,
creation/access timestamps, and timeout. Refresh to reuse it; leave the browser idle
for more than one minute and refresh to see a new ID and a session-destroyed event in
the container log. Redeploy or stop the container to see context lifecycle messages.
The timestamps are epoch milliseconds to make the servlet API values directly visible.

### 4. Concurrency and limitations

- Objective: identify shared state and security gaps.
- Tasks: issue simultaneous requests; document races; explain production protections for hashing, CSRF, cookies, and fixation.
- Acceptance: [ ] limitations are explicit.

#### Concurrency experiment

Servlet containers can call the same servlet instance from multiple request threads.
Do not store request-specific values (IDs, amounts, request/response objects, or
session-specific mutable data) in servlet instance fields. In this app the transfer
servlet shares its service/repository objects, which hold no per-request state; each
transfer uses its own JDBC connection and transaction. The transfer repository locks
the two account rows in ascending ID order with `SELECT ... FOR UPDATE`, then updates
and commits both balances together. This is intended to prevent lost updates for
simultaneous transfers involving the same accounts and reduce deadlocks for opposite
direction transfers. The database remains responsible for coordinating separate
requests; a Java `synchronized` block in one servlet instance would not protect against
other application instances.

Try it against a disposable database with known balances: sign in in two browser tabs
(or send two requests concurrently with the same session cookie), then submit two
transfers from the same source account at nearly the same time. Check both HTTP
responses and the final balances in the database. The final total should be conserved;
requests that together exceed the source balance should not both succeed. Repeat one
request with `failAfterDebit=true`: it should fail and its debit should roll back.
Do not use valuable or production data for this experiment.

There are also application-level compound-operation races to think about. The
authentication filter stores one `savedRequestUri` session attribute: two anonymous
requests for different protected URLs can overwrite that value, so after login the
last stored URL may win. Session attribute access does not make a multi-step workflow
atomic. Keep per-request state in local variables, and use explicit synchronization
or a different storage design only when shared mutable application state truly needs
coordination.

#### Security limitations and production protections

- **Passwords:** `LoginServlet` compares fictional hard-coded plaintext demo values.
  A real system stores salted password hashes made with a password hashing function
  designed to be slow (such as Argon2id, scrypt, or bcrypt), never reversible/plain
  passwords. Use a vetted identity provider or authentication framework where possible.
- **CSRF:** the login and transfer forms have no CSRF token. A browser can attach its
  session cookie to a forged cross-site request. Production state-changing forms need
  validated CSRF tokens (or a framework's equivalent); `SameSite` cookies are useful
  defense in depth, not a substitute in every flow.
- **Cookies and transport:** inspect `JSESSIONID` in `/lifecycle`; this app does not
  explicitly configure `Secure`, `HttpOnly`, or `SameSite` attributes. Production
  deployments should use HTTPS everywhere and configure session cookies with
  `Secure`, `HttpOnly`, and an appropriate `SameSite` policy, plus narrow path/domain
  scope. Do not expose session IDs in logs or user-facing pages.
- **Session fixation:** the login handler calls `request.changeSessionId()` after
  authentication, which rotates the ID while retaining the session and its saved
  request. This is the intended defense in this demo; production authentication
  frameworks should handle rotation and also invalidate sessions when appropriate.
- **Authorization and transfer inputs:** the form accepts a customer ID from the
  browser. The demo checks that the source account belongs to that customer, but
  production code must derive the acting identity from the authenticated principal
  and enforce authorization for every operation server-side.

After trying the simultaneous transfer and reviewing the listed risks, mark the
acceptance item complete. The code and credentials are educational and are not
production-ready.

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

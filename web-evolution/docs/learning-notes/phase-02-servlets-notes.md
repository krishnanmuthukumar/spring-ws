
## Exercise 1

This exercise is a minimal deployable web application. `src/main/webapp/index.html` is the welcome page, `WEB-INF/web.xml` declares the Servlet 6.0 web application, and `pom.xml` packages the app as a WAR. The Servlet API has `provided` scope because Tomcat supplies it at runtime.

From this directory, build the WAR:

```bash
mvn clean package
```

Copy `target/phase-02-servlets.war` into Tomcat 10.1's `webapps` directory and start Tomcat. Open `http://localhost:8080/phase-02-servlets/`; the welcome page should appear. To undeploy, stop Tomcat and remove both the WAR and its expanded `phase-02-servlets` directory from `webapps`, then copy the WAR back and restart to redeploy.

On Windows, use `copy target\phase-02-servlets.war <TOMCAT_HOME>\webapps\` for deployment. Replace `<TOMCAT_HOME>` with the directory where Tomcat is installed.

## Exercise 2

Added a `HelloServlet` class that extends `HttpServlet`. The servlet is mapped to `/hello` in `WEB-INF/web.xml`. When you visit `http://localhost:8080/phase-02-servlets/hello`, the servlet responds with "Hello from a Servlet!".

Added `HelloWebServlet` class with `@WebServlet("/hello-web")` annotation. When you visit `http://localhost:8080/phase-02-servlets/hello-web`, the servlet responds with "Hello from a Web Servlet!".

Both implementations work independently, demonstrating two ways to map servlets: via `web.xml` and via annotations.

## Exercise 3

Added `RequestResponseServlet` class that extends `HttpServlet`. The servlet is mapped to `/request-response` in `WEB-INF/web.xml`. When you visit `http://localhost:8080/phase-02-servlets/request-response`, the servlet reads query parameters, and headers, and responds with an HTML page displaying the received data. The servlet also logs `init` and `destroy` lifecycle callbacks to the console.

writeResponse() method is used to set content type, status, and headers for the response. The servlet correctly handles both GET and POST requests, demonstrating the request/response lifecycle in a servlet.

## Exercise 4

Added `CustomerServlet` class that extends `HttpServlet`. The servlet is mapped to `/customer` in `WEB-INF/web.xml`. When you visit `http://localhost:8080/phase-02-servlets/customer`, the servlet responds with a JSON representation of a customer object. The servlet reads query parameters to customize the response and sets appropriate content type and status for the JSON response.

Also added thread-safe handling of customer data and logs lifecycle callbacks to the console.

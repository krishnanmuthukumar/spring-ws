<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <meta charset="UTF-8">
        <title>Session lifecycle</title>
    </head>

    <body>
        <main>
            <h1>Session lifecycle inspector</h1>
            <p>Session ID: <code>${sessionId}</code></p>
            <p>JSESSIONID cookie on this request: <code>${sessionCookie}</code></p>
            <p>Created: <time>${sessionCreated}</time> (milliseconds since epoch)</p>
            <p>Last accessed: <time>${lastAccessed}</time> (milliseconds since epoch)</p>
            <p>Maximum inactive time: ${timeoutMinutes} minute(s)</p>
            <p>Reload this page to see the same session and cookie. Wait over one minute without requests, then reload
                to create a new session.</p>
            <p>Check the servlet container log for application and session created/destroyed events. Shutdown produces
                the application stopped event.</p>
            <p><a href="${pageContext.request.contextPath}/lifecycle">Refresh session details</a></p>
            <p><a href="${pageContext.request.contextPath}/login">Login page</a></p>
        </main>
    </body>

    </html>
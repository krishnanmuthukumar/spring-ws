<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Demo login</title>
</head>
<body>
<main>
    <h1>Demo login</h1>
    <% if (request.getParameter("loggedOut") != null) { %>
        <p>You have been logged out.</p>
    <% } %>
    <% if (request.getAttribute("loginError") != null) { %>
        <p role="alert"><%= request.getAttribute("loginError") %></p>
    <% } %>
    <form action="${pageContext.request.contextPath}/login" method="post">
        <label for="username">Username</label>
        <input id="username" name="username" autocomplete="username" required>
        <label for="password">Demo password</label>
        <input id="password" name="password" type="password" autocomplete="current-password" required>
        <button type="submit">Log in</button>
    </form>
    <p>Fictional accounts: alice / demo123 or bob / demo123.</p>
    <p>These credentials are for this local learning exercise only.</p>
</main>
</body>
</html>

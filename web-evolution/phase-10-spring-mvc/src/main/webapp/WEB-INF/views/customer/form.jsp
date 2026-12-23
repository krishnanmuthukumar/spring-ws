<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head><meta charset="UTF-8"><title>Create customer</title></head>
<body>
    <h1>Create customer</h1>
    <form action="${pageContext.request.contextPath}/spring/customers" method="post">
        <label>First name <input name="firstName" required></label><br>
        <label>Last name <input name="lastName" required></label><br>
        <label>Email <input type="email" name="email" required></label><br>
        <button type="submit">Create</button>
    </form>
    <p><a href="${pageContext.request.contextPath}/spring/customers">Back to customers</a></p>
</body>
</html>

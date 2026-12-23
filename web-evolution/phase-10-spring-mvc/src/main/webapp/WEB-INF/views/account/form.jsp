<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head><meta charset="UTF-8"><title>Create account</title></head>
<body>
    <h1>Create account</h1>
    <form action="${pageContext.request.contextPath}/spring/accounts" method="post">
        <label>Customer ID <input type="number" name="customerId" min="1" required></label><br>
        <label>Account number <input name="accountNumber" required></label><br>
        <label>Account type
            <select name="accountType" required>
                <option value="SAVINGS">Savings</option>
                <option value="CURRENT">Current</option>
            </select>
        </label><br>
        <label>Balance <input type="number" name="balance" min="1" required></label><br>
        <button type="submit">Create</button>
    </form>
    <p><a href="${pageContext.request.contextPath}/spring/accounts">Back to accounts</a></p>
</body>
</html>

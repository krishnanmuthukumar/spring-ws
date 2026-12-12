<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Transfer funds</title>
</head>
<body>
<main>
    <h1>Transfer funds</h1>
    <form action="${pageContext.request.contextPath}/transfer" method="post">
        <label for="customerId">Customer ID</label>
        <input id="customerId" name="customerId" type="number" min="1" required>

        <label for="fromId">From account ID</label>
        <input id="fromId" name="fromId" type="number" min="1" required>

        <label for="toId">To account ID</label>
        <input id="toId" name="toId" type="number" min="1" required>

        <label for="amount">Amount</label>
        <input id="amount" name="amount" type="number" min="1" required>

        <label for="failAfterDebit">Fail after debit (testing only)</label>
        <select id="failAfterDebit" name="failAfterDebit">
            <option value="false" selected>No</option>
            <option value="true">Yes</option>
        </select>

        <button type="submit">Transfer</button>
    </form>
    <p><a href="${pageContext.request.contextPath}/accounts">Back to accounts</a></p>
</main>
</body>
</html>

<!DOCTYPE html>

<head>
    <meta charset="UTF-8">
    <title>Account Form</title>
</head>

<body>
    <h1>Account Form</h1>
    <form action="accounts" method="post">
        <label for="customer_id">Customer ID:</label>
        <input type="text" id="customer_id" name="customer_id" required><br><br>

        <label for="account_number">Account Number:</label>
        <input type="text" id="account_number" name="account_number" required><br><br>

        <label for="account_type">Account Type:</label>
        <input type="text" id="account_type" name="account_type" required><br><br>

        <label for="balance">Balance:</label>
        <input type="number" id="balance" name="balance" step="0.01" required><br><br>

        <input type="submit" value="Add Account">
    </form>
</body>
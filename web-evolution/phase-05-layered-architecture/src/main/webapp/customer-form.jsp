<!DOCTYPE html>
<html>
<head>
    <title>Customer Registration</title>
</head>
<body>
    <h2>Customer Registration</h2>
    <form action="customers" method="post">
        <label for="firstName">First Name:</label>
        <input type="text" id="firstName" name="first_name" required><br><br>

        <label for="lastName">Last Name:</label>
        <input type="text" id="lastName" name="last_name" required><br><br>

        <label for="email">Email:</label>
        <input type="email" id="email" name="email" required><br><br>

        <input type="submit" value="Register">
    </form>
</body>
</html>
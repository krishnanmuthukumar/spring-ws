<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head><meta charset="UTF-8"><title>Create account</title></head>
<body>
    <h1>Create account</h1>
    <c:if test="${not empty validationErrors}">
        <ul>
            <c:forEach var="error" items="${validationErrors}">
                <li><c:out value="${error.defaultMessage}" /></li>
            </c:forEach>
        </ul>
    </c:if>
    <form action="${pageContext.request.contextPath}/spring/accounts" method="post">
        <label>Customer ID <input type="number" name="customerId" min="1" value="<c:out value='${accountForm.customerId}'/>" required></label><br>
        <label>Account number <input name="accountNumber" value="<c:out value='${accountForm.accountNumber}'/>" required></label><br>
        <label>Account type
            <select name="accountType" required>
                <option value="SAVINGS">Savings</option>
                <option value="CURRENT">Current</option>
            </select>
        </label><br>
        <label>Balance <input type="number" name="balance" min="1" value="<c:out value='${accountForm.balance}'/>" required></label><br>
        <button type="submit">Create</button>
    </form>
    <p><a href="${pageContext.request.contextPath}/spring/accounts">Back to accounts</a></p>
</body>
</html>

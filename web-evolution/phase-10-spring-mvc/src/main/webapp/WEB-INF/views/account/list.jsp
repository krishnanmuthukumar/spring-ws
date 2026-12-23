<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head><meta charset="UTF-8"><title>Accounts</title></head>
<body>
    <h1>Accounts</h1>
    <c:if test="${not empty message}"><p><c:out value="${message}" /></p></c:if>
    <p><a href="${pageContext.request.contextPath}/spring/accounts/new">Create account</a></p>
    <p><a href="${pageContext.request.contextPath}/spring/accounts/api">View account JSON</a></p>
    <c:choose>
        <c:when test="${empty accounts}"><p>No accounts available.</p></c:when>
        <c:otherwise>
            <table border="1">
                <tr><th>ID</th><th>Customer ID</th><th>Number</th><th>Type</th><th>Balance</th></tr>
                <c:forEach var="account" items="${accounts}">
                    <tr>
                        <td><c:out value="${account.accountId}" /></td>
                        <td><c:out value="${account.customerId}" /></td>
                        <td><c:out value="${account.accountNumber}" /></td>
                        <td><c:out value="${account.accountType}" /></td>
                        <td><c:out value="${account.balance}" /></td>
                    </tr>
                </c:forEach>
            </table>
        </c:otherwise>
    </c:choose>
</body>
</html>

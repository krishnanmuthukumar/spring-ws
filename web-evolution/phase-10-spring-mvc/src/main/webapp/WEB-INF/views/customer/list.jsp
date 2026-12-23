<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head><meta charset="UTF-8"><title>Customers</title></head>
<body>
    <h1>Customers</h1>
    <c:if test="${not empty message}"><p><c:out value="${message}" /></p></c:if>
    <p><a href="${pageContext.request.contextPath}/spring/customers/new">Create customer</a></p>
    <p><a href="${pageContext.request.contextPath}/spring/customers/api">View customer JSON</a></p>
    <c:choose>
        <c:when test="${empty customers}"><p>No customers available.</p></c:when>
        <c:otherwise>
            <table border="1">
                <tr><th>ID</th><th>First name</th><th>Last name</th><th>Email</th></tr>
                <c:forEach var="customer" items="${customers}">
                    <tr>
                        <td><c:out value="${customer.customerId}" /></td>
                        <td><c:out value="${customer.firstName}" /></td>
                        <td><c:out value="${customer.lastName}" /></td>
                        <td><c:out value="${customer.email}" /></td>
                    </tr>
                </c:forEach>
            </table>
        </c:otherwise>
    </c:choose>
</body>
</html>

<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head><meta charset="UTF-8"><title>Create customer</title></head>
<body>
    <h1>Create customer</h1>
    <c:if test="${not empty validationErrors}">
        <ul>
            <c:forEach var="error" items="${validationErrors}">
                <li><c:out value="${error.defaultMessage}" /></li>
            </c:forEach>
        </ul>
    </c:if>
    <form action="${pageContext.request.contextPath}/spring/customers" method="post">
        <label>First name <input name="firstName" value="<c:out value='${customerForm.firstName}'/>" required></label><br>
        <label>Last name <input name="lastName" value="<c:out value='${customerForm.lastName}'/>" required></label><br>
        <label>Email <input type="email" name="email" value="<c:out value='${customerForm.email}'/>" required></label><br>
        <button type="submit">Create</button>
    </form>
    <p><a href="${pageContext.request.contextPath}/spring/customers">Back to customers</a></p>
</body>
</html>

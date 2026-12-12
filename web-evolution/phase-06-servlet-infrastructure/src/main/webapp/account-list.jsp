<%@ page contentType="text/html;charset=UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <!DOCTYPE html>
        <html>

        <head>
            <meta charset="UTF-8">
            <title>Accounts List</title>
        </head>

        <body>
            <h1>Accounts List</h1>
            <p><a href="${pageContext.request.contextPath}/transfer">Transfer funds</a></p>
            <p>Signed in as <c:out value="${sessionScope.authenticatedUser}" />.</p>
            <form action="${pageContext.request.contextPath}/logout" method="post">
                <button type="submit">Log out</button>
            </form>
            <c:choose>
                <c:when test="${empty accounts}">
                    <p>No accounts available.</p>
                </c:when>
                <c:otherwise>
                    <table border="1">
                        <tr>
                            <th>Account Number</th>
                            <th>Account Type</th>
                            <th>Balance</th>
                        </tr>
                        <c:forEach var="account" items="${accounts}">
                            <tr>
                                <td>
                                    <c:out value="${account.accountNumber}" />
                                </td>
                                <td>
                                    <c:out value="${account.accountType}" />
                                </td>
                                <td>
                                    <c:out value="${account.balance}" />
                                </td>
                            </tr>
                        </c:forEach>
                    </table>
                </c:otherwise>
            </c:choose>
        </body>
        </html>

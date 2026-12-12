<%@ page contentType="text/html;charset=UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>

        <!DOCTYPE html>
        <html>

        <head>
            <meta charset="UTF-8">
            <title>Customer List</title>
        </head>

        <body>

            <h1>Customer List</h1>

            <c:choose>
                <c:when test="${empty customers}">
                    <p>No customers available.</p>
                </c:when>

                <c:otherwise>
                    <table border="1">
                        <tr>
                            <th>First Name</th>
                            <th>Last Name</th>
                            <th>Email</th>
                        </tr>

                        <c:forEach var="customer" items="${customers}">
                            <tr>
                                <td>
                                    <c:out value="${customer.firstName}" />
                                </td>
                                <td>
                                    <c:out value="${customer.lastName}" />
                                </td>
                                <td>
                                    <c:out value="${customer.email}" />
                                </td>
                            </tr>
                        </c:forEach>

                    </table>
                </c:otherwise>
            </c:choose>

        </body>

        </html>
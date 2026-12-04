<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/shared/header.jspf" %>

<h1>Activity report for ${month}</h1>

<form method="get" action="${pageContext.request.contextPath}/app/maintenance/report">
    <input type="month" name="month" value="${month}">
    <button type="submit">Show</button>
</form>

<table>
    <thead>
    <tr><th>Source</th><th>Total credits</th></tr>
    </thead>
    <tbody>
    <c:forEach var="entry" items="${report}">
        <tr>
            <td>${entry.key}</td>
            <td>${entry.value}</td>
        </tr>
    </c:forEach>
    <c:if test="${empty report}">
        <tr><td colspan="2">No activity this month.</td></tr>
    </c:if>
    </tbody>
</table>

<p><a href="${pageContext.request.contextPath}/app/maintenance">Back to maintenance</a></p>

<%@ include file="/WEB-INF/views/shared/footer.jspf" %>

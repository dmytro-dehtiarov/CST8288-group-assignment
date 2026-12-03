<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/shared/header.jspf" %>

<h1>Statement for ${month}</h1>

<form method="get" action="${pageContext.request.contextPath}/app/ledger/statement">
    <input type="month" name="month" value="${month}">
    <button type="submit">Show</button>
</form>

<p>Balance: ${balance}</p>
<p>Amount to settle: ${toSettle}</p>

<table>
    <thead>
    <tr><th>Date</th><th>Type</th><th>Source</th><th>Amount</th><th>Description</th></tr>
    </thead>
    <tbody>
    <c:forEach var="t" items="${transactions}">
        <tr>
            <td>${t.createdAt}</td>
            <td>${t.type}</td>
            <td>${t.source}</td>
            <td>${t.amount}</td>
            <td><c:out value="${t.description}"/></td>
        </tr>
    </c:forEach>
    <c:if test="${empty transactions}">
        <tr><td colspan="5">No transactions this month.</td></tr>
    </c:if>
    </tbody>
</table>

<%@ include file="/WEB-INF/views/shared/footer.jspf" %>
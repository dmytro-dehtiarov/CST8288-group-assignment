<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/shared/header.jspf" %>

<h1>Statement for ${month}</h1>

<form method="get" action="${pageContext.request.contextPath}/app/ledger/statement">
    <input type="month" name="month" value="${month}">
    <button type="submit">Show</button>
</form>

<c:if test="${param.paid == '1'}"><p>Payment recorded.</p></c:if>

<p>Balance: ${balance}</p>
<p>Amount to settle: ${toSettle}
    <c:if test="${toSettle.signum() > 0}">, due by ${dueDate}</c:if>
</p>

<form method="post" action="${pageContext.request.contextPath}/app/ledger/pay">
    <input type="hidden" name="month" value="${month}">
    <label>Pay
        <input type="number" name="amount" step="0.01" min="0.01"
               value="${toSettle.signum() > 0 ? toSettle : ''}">
    </label>
    <button type="submit">Pay</button>
</form>

<table>
    <thead>
    <tr><th>Date</th><th>Type</th><th>Source</th><th>Amount</th><th>Description</th></tr>
    </thead>
    <tbody>
    <c:forEach var="t" items="${transactions}">
        <tr>
            <td>${t.createdAt()}</td>
            <td>${t.type()}</td>
            <td>${t.source()}</td>
            <td>${t.amount()}</td>
            <td><c:out value="${t.description()}"/></td>
        </tr>
    </c:forEach>
    <c:if test="${empty transactions}">
        <tr><td colspan="5">No transactions this month.</td></tr>
    </c:if>
    </tbody>
</table>

<%@ include file="/WEB-INF/views/shared/footer.jspf" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/shared/header.jspf" %>

<%-- month is only set when the viewer may see the report, so a refused viewer sees just the error --%>
<h1>Activity report<c:if test="${not empty month}"> for ${month}</c:if></h1>

<c:if test="${not empty month}">
<form method="get" action="${pageContext.request.contextPath}/app/maintenance/report">
    <input type="month" name="month" value="${month}">
    <button type="submit">Show</button>
</form>

<h2>Credits by source</h2>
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

<h2>Equipment status</h2>
<table>
    <thead>
    <tr><th>Asset tag</th><th>Category</th><th>Status</th><th>Current user</th><th>Minutes in use</th></tr>
    </thead>
    <tbody>
    <c:forEach var="line" items="${equipment}">
        <tr>
            <td><c:out value="${line.equipment.assetTag}"/></td>
            <td><c:out value="${line.equipment.category}"/></td>
            <td><c:out value="${line.equipment.status}"/></td>
            <td><c:out value="${line.currentUserName}"/></td>
            <td>${line.elapsedMinutes}</td>
        </tr>
    </c:forEach>
    <c:if test="${empty equipment}">
        <tr><td colspan="5">No equipment.</td></tr>
    </c:if>
    </tbody>
</table>

<h2>Stock levels</h2>
<table>
    <thead>
    <tr><th>Name</th><th>Unit</th><th>Current stock</th><th>Reorder level</th><th>Below reorder level</th></tr>
    </thead>
    <tbody>
    <c:forEach var="line" items="${stock}">
        <tr>
            <td><c:out value="${line.name}"/></td>
            <td><c:out value="${line.unit}"/></td>
            <td>${line.currentStock}</td>
            <td>${line.reorderLevel}</td>
            <td>${line.belowReorderLevel ? 'Yes' : 'No'}</td>
        </tr>
    </c:forEach>
    <c:if test="${empty stock}">
        <tr><td colspan="5">No consumables.</td></tr>
    </c:if>
    </tbody>
</table>
</c:if>

<p><a href="${pageContext.request.contextPath}/app/maintenance">Back to maintenance</a></p>

<%@ include file="/WEB-INF/views/shared/footer.jspf" %>

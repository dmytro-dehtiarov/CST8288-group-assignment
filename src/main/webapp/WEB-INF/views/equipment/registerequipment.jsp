<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/shared/header.jspf" %>

<h1>Register equipment</h1>
<c:if test="${param.registered == '1'}"><p>Equipment registered.</p></c:if>

<form method="post" action="${pageContext.request.contextPath}/app/equipment/register">
    <label>Make
        <input name="make" value="<c:out value='${param.make}'/>" required>
    </label>
    <label>Model
        <input name="model" value="<c:out value='${param.model}'/>" required>
    </label>
    <label>Category
        <select name="category" required>
            <option value="">Select a category</option>
            <c:forEach var="cat" items="${categories}">
                <option value="<c:out value='${cat}'/>" ${param.category == cat ? 'selected' : ''}><c:out value="${cat}"/></option>
            </c:forEach>
        </select>
    </label>
    <label>Asset tag
        <input name="assetTag" value="<c:out value='${param.assetTag}'/>" required>
    </label>
    <label>Credit rate per hour
        <input type="number" name="creditRatePerHour" min="0" step="any" value="<c:out value='${param.creditRatePerHour}'/>" required>
    </label>
    <label>Service threshold (hours)
        <input type="number" name="maintenanceThresholdHours" min="1" step="1" value="<c:out value='${param.maintenanceThresholdHours}'/>" required>
    </label>
    <button type="submit">Register equipment</button>
</form>

<h2>Current equipment</h2>
<table>
    <thead>
    <tr><th>Id</th><th>Asset tag</th><th>Make</th><th>Model</th><th>Category</th><th>Credit rate per hour</th><th>Service threshold (hours)</th><th>Status</th></tr>
    </thead>
    <tbody>
    <c:forEach var="item" items="${equipment}">
        <tr>
            <td><c:out value="${item.equipmentId}"/></td>
            <td><c:out value="${item.assetTag}"/></td>
            <td><c:out value="${item.make}"/></td>
            <td><c:out value="${item.model}"/></td>
            <td><c:out value="${item.category}"/></td>
            <td><c:out value="${item.creditRatePerHour}"/></td>
            <td><c:out value="${item.maintenanceThresholdHours}"/></td>
            <td><c:out value="${item.status}"/></td>
        </tr>
    </c:forEach>
    <c:if test="${empty equipment}">
        <tr><td colspan="8">No equipment registered.</td></tr>
    </c:if>
    </tbody>
</table>

<%@ include file="/WEB-INF/views/shared/footer.jspf" %>

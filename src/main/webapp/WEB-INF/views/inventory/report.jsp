<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/shared/header.jspf" %>

<h1>Inventory report</h1>

<table>
    <thead>
    <tr>
        <th>Consumable</th>
        <th>Current stock</th>
        <th>Consumption rate (30-day avg)</th>
        <th>Projected days until depletion</th>
        <th>Reorder level</th>
        <th>Status</th>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="line" items="${report}">
        <c:choose>
            <c:when test="${line.unit == 'KG'}"><c:set var="unitLabel" value="kg"/></c:when>
            <c:when test="${line.unit == 'L'}"><c:set var="unitLabel" value="L"/></c:when>
            <c:otherwise><c:set var="unitLabel" value="unit"/></c:otherwise>
        </c:choose>
        <tr>
            <td><c:out value="${line.name}"/></td>
            <td>${line.currentStock} ${unitLabel}</td>
            <td>${line.consumptionRate} ${unitLabel}/day</td>
            <td>
                <c:choose>
                    <c:when test="${empty line.projectedDaysUntilDepletion}">None (0 usage)</c:when>
                    <c:otherwise>${line.projectedDaysUntilDepletion} days</c:otherwise>
                </c:choose>
            </td>
            <td>${line.reorderLevel} ${unitLabel}</td>
            <td>
                <c:choose>
                    <c:when test="${line.belowReorderLevel}">Low stock (below reorder level)</c:when>
                    <c:otherwise>OK</c:otherwise>
                </c:choose>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty report}">
        <tr><td colspan="6">No consumables registered.</td></tr>
    </c:if>
    </tbody>
</table>

<p><a href="${pageContext.request.contextPath}/app/inventory">Back to inventory</a></p>

<%@ include file="/WEB-INF/views/shared/footer.jspf" %>

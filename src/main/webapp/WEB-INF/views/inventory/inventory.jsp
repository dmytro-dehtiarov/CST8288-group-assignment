<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/shared/header.jspf" %>

<h1>Inventory</h1>
<c:if test="${param.done == 'donated'}"><p>Donation recorded.</p></c:if>
<c:if test="${param.done == 'used'}"><p>Usage recorded.</p></c:if>

<p><a href="${pageContext.request.contextPath}/app/inventory/report">Inventory report</a></p>

<h2>Consumables</h2>
<table>
    <thead>
    <tr><th>Name</th><th>Current stock</th><th>Credit value / unit</th><th>Reorder level</th></tr>
    </thead>
    <tbody>
    <c:forEach var="item" items="${items}">
        <c:choose>
            <c:when test="${item.unit == 'KG'}"><c:set var="unitLabel" value="kg"/></c:when>
            <c:when test="${item.unit == 'L'}"><c:set var="unitLabel" value="L"/></c:when>
            <c:otherwise><c:set var="unitLabel" value="unit"/></c:otherwise>
        </c:choose>
        <tr>
            <td><c:out value="${item.name}"/></td>
            <td>${item.currentStock} ${unitLabel}</td>
            <td>${item.creditValuePerUnit} / ${unitLabel}</td>
            <td>${item.reorderLevel} ${unitLabel}</td>
        </tr>
    </c:forEach>
    <c:if test="${empty items}">
        <tr><td colspan="4">No consumables registered.</td></tr>
    </c:if>
    </tbody>
</table>

<h2>Donate consumable</h2>
<form method="post" action="${pageContext.request.contextPath}/app/inventory/donate">
    <label>Consumable
        <select name="consumableId" required>
            <c:forEach var="item" items="${items}">
                <c:choose>
                    <c:when test="${item.unit == 'KG'}"><c:set var="unitLabel" value="kg"/></c:when>
                    <c:when test="${item.unit == 'L'}"><c:set var="unitLabel" value="L"/></c:when>
                    <c:otherwise><c:set var="unitLabel" value="unit"/></c:otherwise>
                </c:choose>
                <option value="${item.consumableId}"
                        <c:if test="${param.consumableId == item.consumableId}">selected</c:if>>
                    <c:out value="${item.name}"/> (${unitLabel})
                </option>
            </c:forEach>
        </select>
    </label>
    <label>Quantity
        <input type="number" name="quantity" step="0.01" min="0.01"
               value="<c:out value='${param.quantity}'/>" required>
    </label>
    <button type="submit">Donate</button>
</form>

<h2>Use consumable</h2>
<form method="post" action="${pageContext.request.contextPath}/app/inventory/use">
    <label>Consumable
        <select name="consumableId" required>
            <c:forEach var="item" items="${items}">
                <c:choose>
                    <c:when test="${item.unit == 'KG'}"><c:set var="unitLabel" value="kg"/></c:when>
                    <c:when test="${item.unit == 'L'}"><c:set var="unitLabel" value="L"/></c:when>
                    <c:otherwise><c:set var="unitLabel" value="unit"/></c:otherwise>
                </c:choose>
                <option value="${item.consumableId}"
                        <c:if test="${param.consumableId == item.consumableId}">selected</c:if>>
                    <c:out value="${item.name}"/> (${unitLabel})
                </option>
            </c:forEach>
        </select>
    </label>
    <label>Quantity
        <input type="number" name="quantity" step="0.01" min="0.01"
               value="<c:out value='${param.quantity}'/>" required>
    </label>
    <button type="submit">Use</button>
</form>

<%@ include file="/WEB-INF/views/shared/footer.jspf" %>

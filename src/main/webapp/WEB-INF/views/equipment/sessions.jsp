<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/shared/header.jspf" %>

<h1>Equipment check-in and checkout</h1>
<c:if test="${param.done == 'checkedin'}"><p>Equipment checked in.</p></c:if>
<c:if test="${param.done == 'checkedout'}"><p>Equipment checked out.</p></c:if>

<h2>Check in to equipment</h2>
<form method="post" action="${pageContext.request.contextPath}/app/equipment/checkin">
    <c:choose>
        <c:when test="${empty availableEquipment}">
            <p>No equipment is currently available for check-in.</p>
            <button type="submit" disabled>Check in</button>
        </c:when>
        <c:otherwise>
            <label>Equipment
                <select name="equipmentId" required>
                    <option value="">Select equipment</option>
                    <c:forEach var="equipment" items="${availableEquipment}">
                        <option value="<c:out value='${equipment.equipmentId}'/>" <c:if test="${param.equipmentId == equipment.equipmentId}">selected</c:if>><c:out value="${equipment.make}"/> <c:out value="${equipment.model}"/> (<c:out value="${equipment.assetTag}"/>)</option>
                    </c:forEach>
                </select>
            </label>
            <button type="submit">Check in</button>
        </c:otherwise>
    </c:choose>
</form>

<h2>Your active sessions</h2>
<table>
    <thead>
    <tr><th>Session id</th><th>Equipment id</th><th>Category</th><th>Checked in at</th><th>Action</th></tr>
    </thead>
    <tbody>
    <c:forEach var="session" items="${activeSessions}">
        <tr>
            <td><c:out value="${session.sessionId}"/></td>
            <td><c:out value="${session.equipmentId}"/></td>
            <td><c:out value="${equipmentCategories[session.equipmentId]}" default="Unknown"/></td>
            <td><c:out value="${session.checkInAt}"/></td>
            <td>
                <form method="post" action="${pageContext.request.contextPath}/app/equipment/checkout">
                    <input type="hidden" name="sessionId" value="<c:out value='${session.sessionId}'/>">
                    <button type="submit">Check out</button>
                </form>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty activeSessions}">
        <tr><td colspan="5">You have no active equipment sessions.</td></tr>
    </c:if>
    </tbody>
</table>

<h2>Equipment status</h2>
<p>Current equipment availability and open sessions.</p>
<div class="table-scroll" role="region" aria-label="Equipment status report" tabindex="0">
<table>
    <thead>
    <tr><th scope="col">ID</th><th scope="col">Equipment</th><th scope="col">Status</th><th scope="col">Current user</th><th scope="col">Session time</th><th scope="col">Consumables used</th></tr>
    </thead>
    <tbody>
    <c:forEach var="line" items="${equipmentStatusReport}">
        <tr>
            <td><c:out value="${line.equipment.equipmentId}"/></td>
            <td><c:out value="${line.equipment.make}"/> <c:out value="${line.equipment.model}"/> (<c:out value="${line.equipment.assetTag}"/>)</td>
            <td><c:out value="${line.equipment.status}"/></td>
            <td><c:out value="${line.currentUserName}" default="None"/></td>
            <td><c:choose><c:when test="${not empty line.currentUserName}"><c:out value="${line.elapsedMinutes}"/> min</c:when><c:otherwise>N/A</c:otherwise></c:choose></td>
            <td>
                <c:choose>
                    <c:when test="${empty line.consumablesUsed}">None</c:when>
                    <c:otherwise><c:forEach var="consumable" items="${line.consumablesUsed}" varStatus="loop"><c:if test="${not loop.first}">, </c:if><c:out value="${consumable.name}"/></c:forEach></c:otherwise>
                </c:choose>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty equipmentStatusReport}">
        <tr><td colspan="6">No equipment registered.</td></tr>
    </c:if>
    </tbody>
</table>
</div>

<%@ include file="/WEB-INF/views/shared/footer.jspf" %>

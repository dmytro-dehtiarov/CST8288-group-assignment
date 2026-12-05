<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/shared/header.jspf" %>

<h1>Equipment check-in and checkout</h1>
<c:if test="${param.done == 'checkedin'}"><p>Equipment checked in.</p></c:if>
<c:if test="${param.done == 'checkedout'}"><p>Equipment checked out.</p></c:if>

<h2>Check in to equipment</h2>
<form method="post" action="${pageContext.request.contextPath}/app/equipment/checkin">
    <label>Equipment id
        <input type="number" name="equipmentId" min="1" step="1"
               value="<c:out value='${param.equipmentId}'/>" required>
    </label>
    <button type="submit">Check in</button>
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

<%@ include file="/WEB-INF/views/shared/footer.jspf" %>

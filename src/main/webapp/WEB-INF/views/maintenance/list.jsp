<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/shared/header.jspf" %>

<h1>Maintenance</h1>
<c:if test="${param.done == 'scheduled'}"><p>Task scheduled.</p></c:if>
<c:if test="${param.done == 'taken'}"><p>Task taken.</p></c:if>
<c:if test="${param.done == 'completed'}"><p>Task completed.</p></c:if>

<p><a href="${pageContext.request.contextPath}/app/maintenance/report">Activity report</a></p>

<h2>Open alerts</h2>
<table>
    <thead>
    <tr><th>Id</th><th>Equipment id</th><th>Reason</th><th>Details</th><th>Created at</th><th>Task id</th><th>Schedule</th></tr>
    </thead>
    <tbody>
    <c:forEach var="a" items="${alerts}">
        <tr>
            <td>${a.alertId}</td>
            <td>${a.equipmentId}</td>
            <td>${a.reason}</td>
            <td><c:out value="${a.details}"/></td>
            <td>${a.createdAt}</td>
            <td>${a.taskId}</td>
            <td>
                <c:if test="${empty a.taskId}">
                    <form method="post" action="${pageContext.request.contextPath}/app/maintenance/schedule">
                        <input type="hidden" name="equipmentId" value="${a.equipmentId}">
                        <input type="hidden" name="alertId" value="${a.alertId}">
                        <label>Description
                            <input name="description">
                        </label>
                        <label>Date and time
                            <input type="datetime-local" name="scheduledFor">
                        </label>
                        <button type="submit">Schedule</button>
                    </form>
                </c:if>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty alerts}">
        <tr><td colspan="7">No open alerts.</td></tr>
    </c:if>
    </tbody>
</table>

<h2>Schedule a task</h2>
<%-- Refills the fields only when this form, not an alert row, was the one rejected --%>
<c:set var="refill" value="${empty param.alertId}"/>
<form method="post" action="${pageContext.request.contextPath}/app/maintenance/schedule">
    <label>Equipment id
        <input type="number" name="equipmentId" value="<c:if test='${refill}'><c:out value='${param.equipmentId}'/></c:if>">
    </label>
    <label>Description
        <input name="description" value="<c:if test='${refill}'><c:out value='${param.description}'/></c:if>">
    </label>
    <label>Date and time
        <input type="datetime-local" name="scheduledFor" value="<c:if test='${refill}'><c:out value='${param.scheduledFor}'/></c:if>">
    </label>
    <button type="submit">Schedule</button>
</form>

<h2>Open tasks</h2>
<table>
    <thead>
    <tr><th>Id</th><th>Equipment id</th><th>Description</th><th>Scheduled for</th><th>Tech id</th><th>Action</th></tr>
    </thead>
    <tbody>
    <c:forEach var="t" items="${tasks}">
        <tr>
            <td>${t.taskId}</td>
            <td>${t.equipmentId}</td>
            <td><c:out value="${t.description}"/></td>
            <td>${t.scheduledFor}</td>
            <td>${t.techId}</td>
            <td>
                <c:if test="${empty t.techId}">
                    <form method="post" action="${pageContext.request.contextPath}/app/maintenance/take">
                        <input type="hidden" name="taskId" value="${t.taskId}">
                        <button type="submit">Take</button>
                    </form>
                </c:if>
                <c:if test="${t.techId == devTechId}">
                    <form method="post" action="${pageContext.request.contextPath}/app/maintenance/complete">
                        <input type="hidden" name="taskId" value="${t.taskId}">
                        <label>Minutes
                            <input type="number" name="minutesLogged">
                        </label>
                        <button type="submit">Complete</button>
                    </form>
                </c:if>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty tasks}">
        <tr><td colspan="6">No open tasks.</td></tr>
    </c:if>
    </tbody>
</table>

<%@ include file="/WEB-INF/views/shared/footer.jspf" %>

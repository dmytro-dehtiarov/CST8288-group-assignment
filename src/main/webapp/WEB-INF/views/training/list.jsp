<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/shared/header.jspf" %>

<h1>Training sessions</h1>
<c:if test="${param.scheduled == '1'}"><p>Training scheduled.</p></c:if>
<c:if test="${param.recorded == '1'}"><p>Attendance recorded.</p></c:if>

<p><a href="${pageContext.request.contextPath}/app/training/new">Schedule a new session</a></p>

<table>
    <thead>
    <tr><th>Title</th><th>Category</th><th>Starts</th><th>Minutes</th><th>Attendees</th><th>Record attendance</th></tr>
    </thead>
    <tbody>
    <c:forEach var="s" items="${sessions}">
        <tr>
            <td><c:out value="${s.title()}"/></td>
            <td>${s.equipmentCategory()}</td>
            <td>${s.scheduledAt()}</td>
            <td>${s.durationMinutes()}</td>
            <td>${attendeeCounts[s.trainingId()]}</td>
            <td>
                <c:choose>
                    <c:when test="${startedIds.contains(s.trainingId())}">
                        <form method="post" action="${pageContext.request.contextPath}/app/training/attendance">
                            <input type="hidden" name="trainingId" value="${s.trainingId()}">
                            <input type="email" name="email" placeholder="member@ckc.test">
                            <button type="submit">Record</button>
                        </form>
                    </c:when>
                    <c:otherwise>Not started yet</c:otherwise>
                </c:choose>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty sessions}">
        <tr><td colspan="6">No sessions yet.</td></tr>
    </c:if>
    </tbody>
</table>

<%@ include file="/WEB-INF/views/shared/footer.jspf" %>
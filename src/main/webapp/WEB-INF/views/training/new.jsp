<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/shared/header.jspf" %>

<h1>Schedule a training session</h1>
<c:if test="${param.scheduled == '1'}"><p>Training scheduled.</p></c:if>

<form method="post" action="${pageContext.request.contextPath}/app/training/schedule">
    <label>Title
        <input name="title" value="<c:out value='${param.title}'/>">
    </label>
    <label>Equipment category
        <select name="category">
            <c:forEach var="cat" items="${categories}">
                <option value="${cat}" ${param.category == cat ? 'selected' : ''}>${cat}</option>
            </c:forEach>
        </select>
    </label>
    <label>Date and time
        <input type="datetime-local" name="scheduledAt" value="<c:out value='${param.scheduledAt}'/>">
    </label>
    <label>Duration (minutes)
        <input type="number" name="durationMinutes" value="<c:out value='${param.durationMinutes}'/>">
    </label>
    <button type="submit">Schedule</button>
</form>

<%@ include file="/WEB-INF/views/shared/footer.jspf" %>
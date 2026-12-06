<%@ include file="/WEB-INF/views/shared/header.jspf" %>
<c:set var="status" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<h1>
    <c:choose>
        <c:when test="${status == 403}">You don't have access to this page</c:when>
        <c:when test="${status == 404}">Page not found</c:when>
        <c:otherwise>Something went wrong</c:otherwise>
    </c:choose>
</h1>
<p><c:out value="${requestScope['jakarta.servlet.error.message']}"/></p>
<p><a href="${pageContext.request.contextPath}/app/">Back to home</a></p>
<%@ include file="/WEB-INF/views/shared/footer.jspf" %>
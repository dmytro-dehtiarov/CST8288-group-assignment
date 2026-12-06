<%@ include file="/WEB-INF/views/shared/header.jspf" %>
<h1>Log in</h1>
<%-- TEMPORARY: dev login with the sample users until registration and passwords (#20) --%>
<ul>
  <li><a href="${pageContext.request.contextPath}/app/dev-login?user=1">Alice Martin (member)</a></li>
  <li><a href="${pageContext.request.contextPath}/app/dev-login?user=2">Bob Leroux (member)</a></li>
  <li><a href="${pageContext.request.contextPath}/app/dev-login?user=3">Tara Nguyen (trainer)</a></li>
  <li><a href="${pageContext.request.contextPath}/app/dev-login?user=4">Ken Okafor (kitchen tech)</a></li>
</ul>
<%@ include file="/WEB-INF/views/shared/footer.jspf" %>
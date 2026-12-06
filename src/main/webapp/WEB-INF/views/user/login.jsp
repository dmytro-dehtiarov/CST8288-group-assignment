<%@ include file="/WEB-INF/views/shared/header.jspf" %>
<h1>Log in</h1>

<form method="post" action="${pageContext.request.contextPath}/app/login">
  <label>Email
    <input type="email" name="email" value="<c:out value='${param.email}'/>" required>
  </label>
  <label>Password
    <input type="password" name="password" required>
  </label>
  <button type="submit">Log in</button>
</form>

<div class="actions">
  <span>No account?</span>
  <a class="button secondary" href="${pageContext.request.contextPath}/app/register">Register</a>
</div>

<%-- Demo only: one-click login as the sample users, to switch roles quickly during the demo --%>
<details class="demo-login">
  <summary>Demo shortcuts</summary>
  <a href="${pageContext.request.contextPath}/app/dev-login?user=1">Alice (member)</a>
  <a href="${pageContext.request.contextPath}/app/dev-login?user=3">Tara (trainer)</a>
  <a href="${pageContext.request.contextPath}/app/dev-login?user=4">Ken (kitchen tech)</a>
</details>

<%@ include file="/WEB-INF/views/shared/footer.jspf" %>
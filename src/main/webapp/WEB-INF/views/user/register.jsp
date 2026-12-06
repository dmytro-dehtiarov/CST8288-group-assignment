<%@ include file="/WEB-INF/views/shared/header.jspf" %>
<h1>Register</h1>

<form method="post" action="${pageContext.request.contextPath}/app/register">
  <label>Name
    <input name="name" value="<c:out value='${param.name}'/>" required>
  </label>
  <label>Email
    <input type="email" name="email" value="<c:out value='${param.email}'/>" required>
  </label>
  <label>Password
    <input type="password" name="password" required>
  </label>
  <label>Role
    <select name="role" required>
      <option value="MEMBER"       ${param.role == 'MEMBER'       ? 'selected' : ''}>Member</option>
      <option value="TRAINER"      ${param.role == 'TRAINER'      ? 'selected' : ''}>Trainer</option>
      <option value="KITCHEN_TECH" ${param.role == 'KITCHEN_TECH' ? 'selected' : ''}>Kitchen technician</option>
    </select>
  </label>
  <button type="submit">Create account</button>
</form>

<div class="actions">
  <span>Already registered?</span>
  <a class="button secondary" href="${pageContext.request.contextPath}/app/login">Log in</a>
</div>

<%@ include file="/WEB-INF/views/shared/footer.jspf" %>
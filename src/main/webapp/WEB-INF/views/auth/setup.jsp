<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<h1>&#128274; Welcome</h1>
<p class="hint">First time here. Choose the username and password you will use to open this vault.</p>
<form method="post" action="${ctx}/setup">
  <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
  <c:if test="${not empty error}"><p class="error" role="alert"><c:out value="${error}" /></p></c:if>
  <label>Username
    <input name="username" value="<c:out value='${username}' />" autocomplete="username" autocapitalize="none" required autofocus>
  </label>
  <label>Password
    <input type="password" name="password" autocomplete="new-password" required>
  </label>
  <label>Confirm password
    <input type="password" name="confirm" autocomplete="new-password" required>
  </label>
  <button class="btn btn-primary full" type="submit">Create account</button>
</form>

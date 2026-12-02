<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<h1>&#128274; Vault</h1>
<p class="hint">Sign in to open your vault.</p>
<form method="post" action="${ctx}/login">
  <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
  <c:if test="${not empty error}"><p class="error" role="alert"><c:out value="${error}" /></p></c:if>
  <label>Username
    <input name="username" value="<c:out value='${username}' />" autocomplete="username" autocapitalize="none" required autofocus>
  </label>
  <label>Password
    <input type="password" name="password" autocomplete="current-password" required>
  </label>
  <button class="btn btn-primary full" type="submit">Sign in</button>
</form>

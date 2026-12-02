<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="section-head"><h2>Account</h2></div>
<p class="hint">Signed in as <strong><c:out value="${sessionScope.loggedInUser}" /></strong>.</p>
<form class="card stack" method="post" action="${ctx}/account/password">
  <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
  <h3>Change login password</h3>
  <label>Current password <input type="password" name="current" autocomplete="current-password" required></label>
  <label>New password (at least ${minLength} characters) <input type="password" name="next" autocomplete="new-password" required></label>
  <label>Confirm new password <input type="password" name="confirm" autocomplete="new-password" required></label>
  <div class="actions"><button class="btn btn-primary" type="submit">Change password</button></div>
</form>

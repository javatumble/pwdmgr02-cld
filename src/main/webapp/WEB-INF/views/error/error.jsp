<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="empty-state">
  <h2><c:out value="${errorTitle}" /></h2>
  <p><c:out value="${errorMessage}" /></p>
  <a class="btn btn-primary" href="${ctx}/entries">Back to the vault</a>
</div>

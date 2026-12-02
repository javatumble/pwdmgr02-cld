<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover">
  <title><tiles:getAsString name="title" /> - Vault</title>
  <link rel="stylesheet" href="${ctx}/static/css/style.css">
  <script src="${ctx}/static/js/app.js" defer></script>
</head>
<body>
  <div class="layout">
    <tiles:insertAttribute name="sidebar" />
    <main class="main">
      <c:if test="${not empty flashOk}"><div class="alert alert-ok" role="status"><c:out value="${flashOk}" /></div></c:if>
      <c:if test="${not empty flashError}"><div class="alert alert-error" role="alert"><c:out value="${flashError}" /></div></c:if>
      <tiles:insertAttribute name="body" />
    </main>
  </div>
</body>
</html>

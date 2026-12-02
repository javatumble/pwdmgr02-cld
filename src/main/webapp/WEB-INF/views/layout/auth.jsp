<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover">
  <title><tiles:getAsString name="title" /> - Vault</title>
  <link rel="stylesheet" href="${ctx}/static/css/style.css">
</head>
<body class="auth-body">
  <div class="auth-card">
    <tiles:insertAttribute name="body" />
  </div>
</body>
</html>

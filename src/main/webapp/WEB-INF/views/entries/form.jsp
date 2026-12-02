<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="section-head"><h2><c:out value="${formTitle}" /></h2></div>
<form:form modelAttribute="entry" method="post" action="${ctx}${empty entry.id ? '/entries' : '/entries/'}${entry.id}" cssClass="card stack">
  <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
  <label>Title
    <form:input path="title" maxlength="255" autofocus="autofocus" placeholder="e.g. First National Bank" />
    <form:errors path="title" cssClass="field-error" element="p" />
  </label>
  <label>Category
    <form:select path="categoryId">
      <form:option value="" label="Uncategorized" />
      <form:options items="${categories}" itemValue="id" itemLabel="name" />
    </form:select>
  </label>
  <label>Website URL
    <form:input path="url" type="url" maxlength="2048" placeholder="https://..." autocapitalize="none" />
    <form:errors path="url" cssClass="field-error" element="p" />
  </label>
  <div class="row2">
    <label>Username / email
      <form:input path="username" maxlength="255" autocomplete="off" autocapitalize="none" />
      <form:errors path="username" cssClass="field-error" element="p" />
    </label>
    <label>Password
      <span class="pw-row">
        <form:input path="password" id="password" maxlength="512" autocomplete="off" autocapitalize="none" />
        <button class="btn btn-ghost" type="button" data-generate="password">Generate</button>
      </span>
      <form:errors path="password" cssClass="field-error" element="p" />
    </label>
  </div>
  <label>Notes
    <form:textarea path="notes" rows="4" maxlength="4000" />
    <form:errors path="notes" cssClass="field-error" element="p" />
  </label>
  <div class="actions">
    <a class="btn btn-ghost" href="${ctx}/entries">Cancel</a>
    <button class="btn btn-primary" type="submit">Save</button>
  </div>
</form:form>

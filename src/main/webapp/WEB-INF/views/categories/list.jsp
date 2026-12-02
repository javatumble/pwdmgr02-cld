<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="section-head"><h2>Categories</h2></div>
<form class="card stack" method="post" action="${ctx}/categories">
  <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
  <label>New category
    <span class="pw-row">
      <input name="name" maxlength="100" placeholder="e.g. Home utilities" required>
      <button class="btn btn-primary" type="submit">Add</button>
    </span>
  </label>
</form>
<div class="card">
  <c:if test="${empty categories}"><p class="hint">No categories yet.</p></c:if>
  <c:forEach var="c" items="${categories}">
    <div class="cat-row">
      <span class="cat-count">${c.entryCount}</span>
      <form class="rename" method="post" action="${ctx}/categories/${c.id}/rename">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <input name="name" value="<c:out value='${c.name}' />" maxlength="100" aria-label="Category name" required>
        <button class="btn btn-ghost btn-sm" type="submit">Rename</button>
      </form>
      <form class="inline" method="post" action="${ctx}/categories/${c.id}/delete"
            data-confirm="Delete this category? Its entries are kept and become uncategorized.">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <button class="btn btn-danger btn-sm" type="submit">Delete</button>
      </form>
    </div>
  </c:forEach>
</div>

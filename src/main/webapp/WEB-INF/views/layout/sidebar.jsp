<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<aside class="sidebar">
  <h1>&#128274; Vault</h1>
  <nav id="categoryList" aria-label="Categories">
    <a class="cat-item ${empty param.category && empty param.q ? 'active' : ''}" href="${ctx}/entries">All entries</a>
    <c:forEach var="c" items="${sidebarCategories}">
      <a class="cat-item ${param.category == c.id ? 'active' : ''}" href="${ctx}/entries?category=${c.id}">
        <span><c:out value="${c.name}" /></span><span class="cat-count">${c.entryCount}</span>
      </a>
    </c:forEach>
    <a class="cat-item cat-add" href="${ctx}/categories">Manage categories</a>
  </nav>
  <div class="sidebar-footer">
    <a class="btn btn-ghost" href="${ctx}/transfer"><span class="lbl-long">Import / Export</span><span class="lbl-short">&#8645;</span></a>
    <a class="btn btn-ghost" href="${ctx}/account"><span class="lbl-long">Account</span><span class="lbl-short">&#9881;</span></a>
    <form class="inline" method="post" action="${ctx}/logout">
      <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
      <button class="btn btn-ghost full" type="submit">Log out</button>
    </form>
  </div>
</aside>

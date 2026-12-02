<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="section-head">
  <h2><c:choose>
    <c:when test="${not empty q}">Search results (${fn:length(entries)})</c:when>
    <c:otherwise>Entries (${fn:length(entries)})</c:otherwise></c:choose></h2>
  <a id="addEntryBtn" class="btn btn-primary" href="${ctx}/entries/new<c:if test='${not empty selectedCategory}'>?category=${selectedCategory}</c:if>">+ Add entry</a>
</div>
<form class="toolbar" method="get" action="${ctx}/entries">
  <input type="search" name="q" value="<c:out value='${q}' />" placeholder="Search title, URL, username, notes..." aria-label="Search">
  <c:if test="${not empty selectedCategory}"><input type="hidden" name="category" value="${selectedCategory}"></c:if>
  <button class="btn btn-ghost" type="submit">Search</button>
</form>
<c:choose>
  <c:when test="${empty entries}">
    <div class="empty-state">No entries here yet. Use <strong>+ Add entry</strong> to save your first login.</div>
  </c:when>
  <c:otherwise>
    <div class="entries">
      <c:forEach var="e" items="${entries}">
        <%@ include file="_card.jspf" %>
      </c:forEach>
    </div>
  </c:otherwise>
</c:choose>

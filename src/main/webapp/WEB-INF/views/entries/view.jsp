<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="section-head"><h2>Entry details</h2><a class="btn btn-ghost" href="${ctx}/entries">&larr; Back</a></div>
<c:set var="e" value="${entry}" />
<%@ include file="_card.jspf" %>
<p class="hint">Last changed <fmt:formatDate value="${entry.updatedAt}" pattern="yyyy-MM-dd HH:mm" />.</p>

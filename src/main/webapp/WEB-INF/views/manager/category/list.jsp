<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/_taglibs.jspf" %>
<c:set var="pageTitle" value="Quản lý loại đồ uống"/>
<%@ include file="/WEB-INF/views/_header.jspf" %>
<section class="manager-form-panel category-panel" aria-labelledby="category-form-title">
  <h2 id="category-form-title">Thông tin loại đồ uống</h2>
  <c:if test="${not empty error}"><div class="msg err" role="alert"><c:out value="${error}"/></div></c:if>
  <form method="post" action="${ctx}/manager/categories/save" class="form">
    <input type="hidden" name="id" value="${category.id}">
    <label for="name">Tên loại</label>
    <input type="text" id="name" name="name" maxlength="100" value="<c:out value='${category.name}'/>" required>
    <div class="actions">
      <button type="submit" class="btn manager-save">${category.id == 0 ? 'Thêm mới' : 'Cập nhật'}</button>
      <c:if test="${category.id != 0}">
        <button type="submit" class="btn manager-delete" formaction="${ctx}/manager/categories/delete"
                formnovalidate onclick="return confirm('Xóa loại đồ uống này?')">Xóa</button>
      </c:if>
      <a class="btn manager-cancel" href="${ctx}/manager/categories">Làm mới</a>
    </div>
  </form>
</section>
<h2>Danh sách loại đồ uống</h2>
<div class="table-wrap">
  <table class="responsive manager-table">
    <thead><tr><th>ID</th><th>Tên loại</th><th>Thao tác</th></tr></thead>
    <tbody>
      <c:forEach var="c" items="${categories}">
        <tr>
          <td data-label="ID">${c.id}</td>
          <td data-label="Tên loại"><c:out value="${c.name}"/></td>
          <td data-label="Thao tác">
            <a class="btn manager-edit" href="${ctx}/manager/categories/edit?id=${c.id}">Chỉnh sửa</a>
          </td>
        </tr>
      </c:forEach>
    </tbody>
  </table>
  <c:if test="${empty categories}"><p class="empty">Chưa có loại đồ uống nào.</p></c:if>
</div>
<%@ include file="/WEB-INF/views/_footer.jspf" %>

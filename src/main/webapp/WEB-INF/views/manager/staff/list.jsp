<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/_taglibs.jspf" %>
<c:set var="pageTitle" value="Quản lý nhân viên"/>
<%@ include file="/WEB-INF/views/_header.jspf" %>
<div class="manager-list-heading">
  <h2>Danh sách nhân viên</h2>
  <a class="btn manager-add" href="${ctx}/manager/staff/new">Thêm mới</a>
</div>
<form method="get" action="${ctx}/manager/staff" class="search">
  <label>Họ tên
    <input type="text" name="fullname" value="<c:out value='${fullname}'/>">
  </label>
  <label>Email
    <input type="text" name="email" value="<c:out value='${email}'/>">
  </label>
  <label>Trạng thái
    <select name="status">
      <option value="">Tất cả</option>
      <option value="1" ${status == '1' ? 'selected' : ''}>Hoạt động</option>
      <option value="0" ${status == '0' ? 'selected' : ''}>Bị khóa</option>
    </select>
  </label>
  <button type="submit" class="primary">Tìm</button>
</form>
<div class="table-wrap">
  <table class="responsive manager-table">
    <thead><tr><th>ID</th><th>Email</th><th>Họ và tên</th><th>Số điện thoại</th><th>Vai trò</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
    <tbody>
      <c:forEach var="u" items="${pg.items}">
        <tr>
          <td data-label="ID">${u.id}</td>
          <td data-label="Email"><c:out value="${u.email}"/></td>
          <td data-label="Họ và tên"><c:out value="${u.fullname}"/></td>
          <td data-label="Số điện thoại"><c:out value="${u.phone}"/></td>
          <td data-label="Vai trò"><c:out value="${u.manager ? 'Quản lý' : 'Nhân viên'}"/></td>
          <td data-label="Trạng thái">
            <c:choose>
              <c:when test="${u.enabled}"><span class="tag ok">Hoạt động</span></c:when>
              <c:otherwise><span class="tag err">Bị khóa</span></c:otherwise>
            </c:choose>
          </td>
          <td data-label="Thao tác">
            <div class="actions">
              <a class="btn manager-edit" href="${ctx}/manager/staff/edit?id=${u.id}">Cập nhật</a>
              <form method="post" action="${ctx}/manager/staff/reset-password"
                    onsubmit="return confirm('Cấp lại mật khẩu và gửi email cho nhân viên này?')">
                <input type="hidden" name="id" value="${u.id}">
                <button type="submit" class="link">Cấp lại mật khẩu</button>
              </form>
              <form method="post" action="${ctx}/manager/staff/delete"
                    onsubmit="return confirm('Xóa nhân viên này?')">
                <input type="hidden" name="id" value="${u.id}">
                <button type="submit" class="btn manager-delete">Xóa</button>
              </form>
            </div>
          </td>
        </tr>
      </c:forEach>
    </tbody>
  </table>
  <c:if test="${empty pg.items}"><p class="empty">Không có nhân viên nào phù hợp.</p></c:if>
</div>
<%@ include file="/WEB-INF/views/_pager.jspf" %>
<%@ include file="/WEB-INF/views/_footer.jspf" %>

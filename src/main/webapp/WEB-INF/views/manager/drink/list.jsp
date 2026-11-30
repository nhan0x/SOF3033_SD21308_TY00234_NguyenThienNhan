<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/_taglibs.jspf" %>
<c:set var="pageTitle" value="Quản lý đồ uống"/>
<%@ include file="/WEB-INF/views/_header.jspf" %>
<div class="manager-list-heading">
  <h2>Danh sách đồ uống</h2>
  <a class="btn manager-add" href="${ctx}/manager/drinks/add">Thêm mới</a>
</div>

<form method="get" action="${ctx}/manager/drinks" class="search">
  <label>Tên đồ uống
    <input type="text" name="keyword" value="<c:out value='${keyword}'/>" placeholder="Tìm theo tên">
  </label>
  <label>Loại
    <select name="categoryId">
      <option value="">Tất cả</option>
      <c:forEach var="c" items="${categories}">
        <option value="${c.id}" ${c.id == categoryId ? 'selected' : ''}><c:out value="${c.name}"/></option>
      </c:forEach>
    </select>
  </label>
  <label>Trạng thái
    <select name="status">
      <option value="">Tất cả</option>
      <option value="1" ${status == '1' ? 'selected' : ''}>Đang bán</option>
      <option value="0" ${status == '0' ? 'selected' : ''}>Ngừng bán</option>
    </select>
  </label>
  <button type="submit" class="primary">Tìm</button>
</form>

<div class="table-wrap">
  <table class="responsive manager-table">
    <thead>
      <tr><th>ID</th><th>Tên</th><th>Danh mục</th><th>Mô tả</th><th>Ảnh</th><th class="num">Giá (VNĐ)</th><th class="num">Giảm giá</th><th>Hiển thị</th><th>Hành động</th></tr>
    </thead>
    <tbody>
      <c:forEach var="d" items="${pg.items}">
        <c:set var="img" value="${empty d.image ? 'no-image.svg' : d.image}"/>
        <tr>
          <td data-label="ID"><c:out value="${d.id}"/></td>
          <td data-label="Tên"><c:out value="${d.name}"/></td>
          <td data-label="Danh mục"><c:out value="${categoryNames[d.categoryId]}"/></td>
          <td data-label="Mô tả"><c:out value="${d.description}"/></td>
          <td data-label="Ảnh">
            <img class="thumb" src="<c:out value='${ctx}/images/${img}'/>" alt=""
                 onerror="this.onerror=null;this.src='${ctx}/images/no-image.svg'">
          </td>
          <td data-label="Giá (VNĐ)" class="num"><fmt:formatNumber value="${d.unitPrice}" pattern="#,##0"/></td>
          <td data-label="Giảm giá" class="num"><fmt:formatNumber value="${d.discount * 100}" pattern="0.##"/>%</td>
          <td data-label="Hiển thị">
            <c:choose>
              <c:when test="${d.available}"><span class="tag ok">Có</span></c:when>
              <c:otherwise><span class="tag off">Không</span></c:otherwise>
            </c:choose>
          </td>
          <td data-label="Hành động">
            <div class="actions">
              <a class="btn manager-edit" href="${ctx}/manager/drinks/edit?id=${d.id}">Sửa</a>
              <form method="post" action="${ctx}/manager/drinks/delete"
                    onsubmit="return confirm('Xóa đồ uống này?')">
                <input type="hidden" name="id" value="${d.id}">
                <button type="submit" class="btn manager-delete">Xóa</button>
              </form>
            </div>
          </td>
        </tr>
      </c:forEach>
    </tbody>
  </table>
  <c:if test="${empty pg.items}"><p class="empty">Không có đồ uống nào phù hợp.</p></c:if>
</div>
<%@ include file="/WEB-INF/views/_pager.jspf" %>
<%@ include file="/WEB-INF/views/_footer.jspf" %>

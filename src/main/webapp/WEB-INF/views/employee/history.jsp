<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/_taglibs.jspf" %>
<c:set var="pageTitle" value="Lịch sử hóa đơn"/>
<%@ include file="/WEB-INF/views/_header.jspf" %>
<div class="manager-list-heading">
  <h2>Lịch sử hóa đơn</h2>
  <a class="btn primary" href="${ctx}/employee/pos">Bán hàng</a>
</div>
<div class="table-wrap">
  <table class="responsive manager-table">
    <thead><tr><th>Mã phiếu</th><th>Ngày tạo</th><th>Trạng thái</th><th>Hành động</th></tr></thead>
    <tbody>
      <c:forEach var="order" items="${pg.items}">
        <tr>
          <td data-label="Mã phiếu">${order.id}</td>
          <td data-label="Ngày tạo"><fmt:formatDate value="${order.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td>
          <td data-label="Trạng thái">${order.status == 0 ? 'Đang xử lý' : order.status == 1 ? 'Đã thanh toán' : 'Đã hủy'}</td>
          <td data-label="Hành động"><a href="${ctx}/employee/pos?billId=${order.id}">Xem phiếu</a></td>
        </tr>
      </c:forEach>
    </tbody>
  </table>
  <c:if test="${empty pg.items}"><p class="empty">Bạn chưa tạo hóa đơn nào.</p></c:if>
</div>
<%@ include file="/WEB-INF/views/_pager.jspf" %>
<%@ include file="/WEB-INF/views/_footer.jspf" %>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/_taglibs.jspf" %>
<c:set var="pageTitle" value="Bán hàng"/>
<%@ include file="/WEB-INF/views/_header.jspf" %>
<c:set var="pending" value="${empty bill or bill.status == 0}"/>
<div class="pos-layout">
  <section aria-labelledby="products-title">
    <div class="manager-list-heading">
      <h2 id="products-title">Danh sách sản phẩm</h2>
      <form method="get" action="${ctx}/employee/pos" role="search">
        <input type="hidden" name="billId" value="${empty bill ? 0 : bill.id}">
        <input name="keyword" aria-label="Tìm đồ uống" placeholder="Tìm kiếm..."
               value="<c:out value='${keyword}'/>">
        <button type="submit">Tìm</button>
      </form>
    </div>
    <div class="pos-products">
      <c:forEach var="product" items="${products}">
        <article class="pos-product">
          <c:set var="image" value="${empty product.image ? 'no-image.svg' : product.image}"/>
          <img src="<c:out value='${ctx}/images/${image}'/>" alt=""
               onerror="this.onerror=null;this.src='${ctx}/images/no-image.svg'">
          <div class="pos-price">
            <strong><c:out value="${product.name}"/></strong>
            <span><fmt:formatNumber value="${product.unitPrice * (1 - product.discount)}" pattern="#,##0"/>đ</span>
          </div>
          <c:if test="${pending}">
            <form method="post" action="${ctx}/employee/pos/init">
              <input type="hidden" name="billId" value="${empty bill ? 0 : bill.id}">
              <input type="hidden" name="drinkId" value="${product.id}">
              <button type="submit" class="primary">Thêm</button>
            </form>
          </c:if>
        </article>
      </c:forEach>
      <c:if test="${empty products}"><p>Không tìm thấy đồ uống phù hợp.</p></c:if>
    </div>
  </section>
  <section class="pos-order" aria-labelledby="order-title">
    <a href="${ctx}/employee/pos/history">Lịch sử hóa đơn</a>
    <h2 id="order-title">Đơn hàng<c:if test="${not empty bill}"> #${bill.id}</c:if></h2>
    <c:if test="${empty lines}"><p>Chưa có đồ uống trong đơn.</p></c:if>
    <c:if test="${not empty lines}">
      <table>
        <thead><tr><th>Tên</th><th>Số lượng</th><th class="num">Thành tiền</th></tr></thead>
        <tbody>
          <c:forEach var="line" items="${lines}">
            <tr>
              <td><c:out value="${drinkById[line.drinkId].name}"/></td>
              <td>
                <c:choose>
                  <c:when test="${pending}">
                    <form method="post" action="${ctx}/employee/pos/update-quantity" class="actions">
                      <input type="hidden" name="billId" value="${bill.id}">
                      <input type="hidden" name="drinkId" value="${line.drinkId}">
                      <button name="action" value="decrease" aria-label="Giảm số lượng">−</button>
                      ${line.quantity}
                      <button name="action" value="increase" aria-label="Tăng số lượng">+</button>
                      <button name="action" value="remove" aria-label="Xóa đồ uống">×</button>
                    </form>
                  </c:when>
                  <c:otherwise>${line.quantity}</c:otherwise>
                </c:choose>
              </td>
              <td class="num"><fmt:formatNumber value="${line.quantity * line.unitPrice * (1 - line.discount)}" pattern="#,##0"/>đ</td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </c:if>
    <p class="pos-price"><strong>Tổng</strong><strong><fmt:formatNumber value="${total}" pattern="#,##0"/>đ</strong></p>
    <c:if test="${not empty bill and pending}">
      <form method="post" class="actions">
        <input type="hidden" name="billId" value="${bill.id}">
        <button formaction="${ctx}/employee/pos/checkout" class="primary" ${empty lines ? 'disabled' : ''}>Hoàn thành đơn</button>
        <button formaction="${ctx}/employee/pos/cancel" onclick="return confirm('Hủy đơn hàng này?')">Hủy đơn</button>
      </form>
    </c:if>
    <c:if test="${not pending}"><a href="${ctx}/employee/pos">Tạo đơn mới</a></c:if>
  </section>
</div>
<%@ include file="/WEB-INF/views/_footer.jspf" %>

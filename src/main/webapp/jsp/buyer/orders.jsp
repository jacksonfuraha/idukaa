<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<% String ctx = request.getContextPath(); %>
<!DOCTYPE html><html lang="en">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1.0">
<title>My Orders - IDUKA</title>
<jsp:include page="../common/css_embed.jsp"/>
<jsp:include page="../common/css_dashboard_embed.jsp"/>
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
<style>
.order-card{background:#fff;border-radius:12px;padding:20px;margin-bottom:16px;box-shadow:0 2px 10px rgba(0,0,0,.06);border-left:4px solid #e0e0e0}
.order-card.CONFIRMED{border-left-color:#27ae60}
.order-card.PENDING{border-left-color:#f39c12}
.order-card.SHIPPED{border-left-color:#3498db}
.order-card.DELIVERED{border-left-color:#6c63ff}
.order-card.CANCELLED{border-left-color:#e74c3c}
.order-header{display:flex;justify-content:space-between;align-items:center;margin-bottom:14px}
.order-id{font-weight:700;color:#6c63ff}
.order-body{display:grid;grid-template-columns:1fr 1fr;gap:10px;font-size:.9rem}
.order-field label{color:#888;font-size:.8rem;display:block}
.order-field span{font-weight:600;color:#333}
.payslip-box{background:linear-gradient(135deg,#f0fff4,#e8f5e9);border:1px solid #81c784;border-radius:10px;padding:14px;margin-top:14px}
.payslip-box .ref{font-size:1.1rem;font-weight:700;color:#2e7d32;letter-spacing:2px}
.badge-pay{display:inline-block;padding:3px 12px;border-radius:50px;font-size:.75rem;font-weight:700}
.badge-PAID{background:#d4edda;color:#155724}
.badge-UNPAID{background:#fff3cd;color:#856404}
</style>
</head>
<body><jsp:include page="../common/header.jsp"/>
<div class="container mt-4">
  <h2 class="page-title"><i class="fas fa-box"></i> My Orders</h2>
  <c:if test="${not empty param.success}">
    <div class="alert alert-success"><i class="fas fa-check-circle"></i> ${param.success}</div>
  </c:if>
  <c:choose>
    <c:when test="${empty orders}">
      <div class="empty-state"><i class="fas fa-box-open fa-3x"></i><p>No orders yet.</p>
        <a href="<%=ctx%>/home" class="btn-primary" style="display:inline-block;margin-top:12px">Shop Now</a>
      </div>
    </c:when>
    <c:otherwise>
      <c:forEach var="o" items="${orders}">
      <div class="order-card ${o.status}">
        <div class="order-header">
          <div>
            <span class="order-id">Order #${o.id}</span>
            <span class="badge-status badge-${o.status.toLowerCase()}" style="margin-left:10px">${o.status}</span>
            <span class="badge-pay badge-${o.paymentStatus}" style="margin-left:6px">${o.paymentStatus}</span>
          </div>
          <small style="color:#aaa"><fmt:formatDate value="${o.createdAt}" pattern="dd MMM yyyy HH:mm"/></small>
        </div>
        <div class="order-body">
          <div class="order-field"><label>Product</label><span>${o.productName}</span></div>
          <div class="order-field"><label>Seller</label><span>${o.sellerName}</span></div>
          <div class="order-field"><label>Quantity</label><span>${o.quantity} item(s)</span></div>
          <div class="order-field"><label>Total Amount</label><span style="color:#6c63ff;font-size:1.05rem">RWF ${o.totalPrice}</span></div>
          <div class="order-field"><label>Payment Method</label><span>${o.paymentMethod}</span></div>
          <div class="order-field"><label>Delivery To</label><span>${o.deliveryAddress}</span></div>
        </div>
        <%-- Show payslip box if confirmed/paid --%>
        <c:if test="${o.status == 'CONFIRMED' or o.status == 'SHIPPED' or o.status == 'DELIVERED'}">
        <div class="payslip-box">
          <div style="display:flex;justify-content:space-between;align-items:center">
            <div>
              <div style="font-size:.85rem;color:#388e3c;margin-bottom:4px"><i class="fas fa-receipt"></i> Payment Receipt</div>
              <c:choose>
                <c:when test="${not empty o.paymentRef}">
                  <div class="ref">${o.paymentRef}</div>
                  <div style="font-size:.78rem;color:#555;margin-top:3px">Keep this reference number for your records</div>
                </c:when>
                <c:otherwise>
                  <div style="color:#555;font-size:.85rem">Receipt will appear here once confirmed</div>
                </c:otherwise>
              </c:choose>
            </div>
            <i class="fas fa-check-circle fa-2x" style="color:#27ae60;opacity:.6"></i>
          </div>
          <c:if test="${o.payslipSent}">
            <div style="margin-top:8px;font-size:.78rem;color:#388e3c"><i class="fas fa-envelope-check"></i> ✉️ Payslip emailed to you</div>
          </c:if>
        </div>
        </c:if>
      </div>
      </c:forEach>
    </c:otherwise>
  </c:choose>
</div>
<script src="<%=ctx%>/js/main.js"></script>
</body></html>

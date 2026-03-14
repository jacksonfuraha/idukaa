package com.iduka.servlet;

import com.iduka.dao.OrderDAO;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.*;
import java.io.IOException;

@WebServlet("/seller/updateOrder")
public class UpdateOrderServlet extends HttpServlet {
    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            int    orderId   = Integer.parseInt(req.getParameter("orderId"));
            String newStatus = req.getParameter("status");
            orderDAO.updateStatus(orderId, newStatus);
            // When CONFIRMED: payment ref generated + payslip email sent automatically by DAO
            String msg = "CONFIRMED".equals(newStatus)
                ? "Order+confirmed!+Payment+receipt+sent+to+buyer's+email."
                : "Order+status+updated+to+" + newStatus;
            res.sendRedirect(req.getContextPath() + "/seller/dashboard?success=" + msg);
        } catch (Exception e) { throw new ServletException(e); }
    }
}

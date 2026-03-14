package com.iduka.util;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.Properties;

/**
 * Sends payslip emails to buyers when order is confirmed.
 * Configure SMTP settings below (Gmail example shown).
 */
public class EmailService {

    // ── CONFIGURE YOUR EMAIL HERE ──────────────────────────────────────
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";
    private static final String FROM_EMAIL = "noreply.iduka@gmail.com"; // change to your Gmail
    private static final String FROM_PASS  = "your_app_password_here";  // Gmail App Password
    private static final String FROM_NAME  = "IDUKA Marketplace";
    // ────────────────────────────────────────────────────────────────────

    public static void sendPayslip(
            String toEmail, String buyerName,
            int orderId, String productName,
            int quantity, double unitPrice, double totalPrice,
            String paymentRef, String paymentMethod,
            String deliveryAddress, String sellerName) {

        // Run in background thread so it doesn't block the HTTP request
        new Thread(() -> {
            try {
                Properties props = new Properties();
                props.put("mail.smtp.auth",            "true");
                props.put("mail.smtp.starttls.enable", "true");
                props.put("mail.smtp.host",             SMTP_HOST);
                props.put("mail.smtp.port",             SMTP_PORT);
                props.put("mail.smtp.ssl.trust",        SMTP_HOST);

                Session session = Session.getInstance(props, new Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(FROM_EMAIL, FROM_PASS);
                    }
                });

                Message msg = new MimeMessage(session);
                msg.setFrom(new InternetAddress(FROM_EMAIL, FROM_NAME));
                msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
                msg.setSubject("✅ IDUKA Order #" + orderId + " Confirmed - Payment Receipt");
                msg.setContent(buildPayslipHtml(
                    buyerName, orderId, productName, quantity,
                    unitPrice, totalPrice, paymentRef, paymentMethod,
                    deliveryAddress, sellerName), "text/html; charset=utf-8");

                Transport.send(msg);
                System.out.println("Payslip email sent to: " + toEmail);
            } catch (Exception e) {
                System.err.println("Email send failed: " + e.getMessage());
                // Don't throw - email failure should not block order flow
            }
        }).start();
    }

    private static String buildPayslipHtml(
            String buyerName, int orderId, String productName,
            int quantity, double unitPrice, double totalPrice,
            String paymentRef, String paymentMethod,
            String deliveryAddress, String sellerName) {

        return "<!DOCTYPE html><html><head><meta charset='UTF-8'>" +
        "<style>" +
        "body{font-family:Arial,sans-serif;background:#f5f7fa;margin:0;padding:20px}" +
        ".card{max-width:600px;margin:0 auto;background:#fff;border-radius:12px;overflow:hidden;box-shadow:0 4px 20px rgba(0,0,0,.1)}" +
        ".header{background:linear-gradient(135deg,#6c63ff,#a855f7);padding:30px;text-align:center;color:#fff}" +
        ".header h1{margin:0;font-size:1.8rem}" +
        ".header p{margin:6px 0 0;opacity:.85}" +
        ".body{padding:30px}" +
        ".row{display:flex;justify-content:space-between;padding:10px 0;border-bottom:1px solid #f0f0f0}" +
        ".row:last-child{border:none}" +
        ".label{color:#888;font-size:.9rem}" +
        ".value{font-weight:600;color:#333}" +
        ".total-row{background:#f5f7ff;border-radius:8px;padding:16px;margin:20px 0;display:flex;justify-content:space-between}" +
        ".total-label{font-size:1.1rem;font-weight:700;color:#6c63ff}" +
        ".total-amount{font-size:1.4rem;font-weight:700;color:#6c63ff}" +
        ".badge{display:inline-block;background:#d4edda;color:#155724;padding:4px 14px;border-radius:50px;font-size:.85rem;font-weight:600}" +
        ".footer{background:#f9f9f9;padding:20px;text-align:center;color:#aaa;font-size:.8rem}" +
        ".ref-box{background:#fff3cd;border:1px solid #ffc107;border-radius:8px;padding:14px;margin:16px 0;text-align:center}" +
        ".ref-box .ref-num{font-size:1.3rem;font-weight:700;color:#856404;letter-spacing:2px}" +
        "</style></head><body>" +
        "<div class='card'>" +
        "  <div class='header'>" +
        "    <h1>🛍️ IDUKA</h1>" +
        "    <p>Rwanda's Digital Marketplace</p>" +
        "  </div>" +
        "  <div class='body'>" +
        "    <h2 style='color:#333;margin-top:0'>Payment Receipt</h2>" +
        "    <p>Dear <strong>" + buyerName + "</strong>, your order has been <span class='badge'>✅ Confirmed</span></p>" +
        "    <div class='ref-box'>" +
        "      <div style='color:#856404;font-size:.85rem;margin-bottom:4px'>Payment Reference Number</div>" +
        "      <div class='ref-num'>" + paymentRef + "</div>" +
        "    </div>" +
        "    <div class='row'><span class='label'>Order ID</span><span class='value'>#" + orderId + "</span></div>" +
        "    <div class='row'><span class='label'>Product</span><span class='value'>" + productName + "</span></div>" +
        "    <div class='row'><span class='label'>Seller</span><span class='value'>" + sellerName + "</span></div>" +
        "    <div class='row'><span class='label'>Quantity</span><span class='value'>" + quantity + " item(s)</span></div>" +
        "    <div class='row'><span class='label'>Unit Price</span><span class='value'>RWF " + String.format("%,.2f", unitPrice) + "</span></div>" +
        "    <div class='row'><span class='label'>Payment Method</span><span class='value'>" + paymentMethod + "</span></div>" +
        "    <div class='row'><span class='label'>Delivery Address</span><span class='value'>" + deliveryAddress + "</span></div>" +
        "    <div class='total-row'>" +
        "      <span class='total-label'>Total Amount Paid</span>" +
        "      <span class='total-amount'>RWF " + String.format("%,.2f", totalPrice) + "</span>" +
        "    </div>" +
        "    <p style='color:#666;font-size:.9rem'>Keep this reference number for your records. " +
        "Contact the seller if you have any questions about your order.</p>" +
        "  </div>" +
        "  <div class='footer'>IDUKA - Empowering Rwanda's Youth Through Digital Commerce<br>" +
        "  This is an automated receipt. Do not reply to this email.</div>" +
        "</div></body></html>";
    }
}

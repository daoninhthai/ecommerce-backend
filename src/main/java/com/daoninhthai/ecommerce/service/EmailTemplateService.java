package com.daoninhthai.ecommerce.service;

import com.daoninhthai.ecommerce.entity.Order;
import com.daoninhthai.ecommerce.entity.OrderItem;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailTemplateService {

    public String buildOrderConfirmationHtml(Order order) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body>");
        sb.append("<h1>Order Confirmation</h1>");
        sb.append("<p>Thank you for your order!</p>");
        sb.append("<p>Order #").append(order.getId()).append("</p>");
        sb.append("<table border='1' cellpadding='5'>");
        sb.append("<tr><th>Product</th><th>Qty</th><th>Price</th><th>Subtotal</th></tr>");

        for (OrderItem item : order.getItems()) {
            sb.append("<tr>")
                    .append("<td>").append(item.getProductName()).append("</td>")
                    .append("<td>").append(item.getQuantity()).append("</td>")
                    .append("<td>").append(item.getPrice()).append("</td>")
                    .append("<td>").append(item.getSubtotal()).append("</td>")
                    .append("</tr>");
        }

        sb.append("</table>");
        sb.append("<p><strong>Total: ").append(order.getTotalAmount()).append("</strong></p>");
        sb.append("<p>Shipping to: ").append(order.getShippingAddress()).append("</p>");
        sb.append("</body></html>");
        return sb.toString();
    }

    public String buildShippingUpdateHtml(String trackingNumber, String status) {
        return "<html><body>" +
                "<h1>Shipping Update</h1>" +
                "<p>Your order has been updated!</p>" +
                "<p>Tracking Number: <strong>" + trackingNumber + "</strong></p>" +
                "<p>Status: <strong>" + status + "</strong></p>" +
                "</body></html>";
    }

    public String buildPasswordResetHtml(String resetLink) {
        return "<html><body>" +
                "<h1>Password Reset</h1>" +
                "<p>You requested a password reset. Click the link below:</p>" +
                "<p><a href='" + resetLink + "'>Reset Password</a></p>" +
                "<p>This link expires in 1 hour.</p>" +
                "<p>If you didn't request this, please ignore this email.</p>" +
                "</body></html>";
    }
}

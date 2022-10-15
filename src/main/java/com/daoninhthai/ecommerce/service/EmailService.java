package com.daoninhthai.ecommerce.service;

import com.daoninhthai.ecommerce.entity.Order;
import com.daoninhthai.ecommerce.exception.ResourceNotFoundException;
import com.daoninhthai.ecommerce.repository.OrderRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final EmailTemplateService templateService;
    private final OrderRepository orderRepository;

    @Value("${spring.mail.username:noreply@ecommerce.com}")
    private String fromEmail;

    @Async("emailTaskExecutor")
    public void sendOrderConfirmation(Long orderId) {
        try {
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

            String html = templateService.buildOrderConfirmationHtml(order);
            sendHtmlEmail(order.getUser().getEmail(),
                    "Order Confirmation #" + order.getId(), html);

            log.info("Sent order confirmation email for order {}", orderId);
        } catch (Exception e) {
            log.error("Failed to send order confirmation email for order {}", orderId, e);
        }
    }

    @Async("emailTaskExecutor")
    public void sendShippingUpdate(String email, String trackingNumber, String status) {
        try {
            String html = templateService.buildShippingUpdateHtml(trackingNumber, status);
            sendHtmlEmail(email, "Shipping Update - " + trackingNumber, html);
            log.info("Sent shipping update email for tracking {}", trackingNumber);
        } catch (Exception e) {
            log.error("Failed to send shipping update email for tracking {}", trackingNumber, e);
        }
    }

    @Async("emailTaskExecutor")
    public void sendPasswordReset(String email, String resetLink) {
        try {
            String html = templateService.buildPasswordResetHtml(resetLink);
            sendHtmlEmail(email, "Password Reset Request", html);
            log.info("Sent password reset email to {}", email);
        } catch (Exception e) {
            log.error("Failed to send password reset email to {}", email, e);
        }
    }

    private void sendHtmlEmail(String to, String subject, String htmlContent) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom(fromEmail);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlContent, true);
        mailSender.send(message);
    }
}

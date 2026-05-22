package com.app.TechBazaar.API;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailMessage;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.app.TechBazaar.Model.Orders;
import com.app.TechBazaar.Model.Orders.PaymentMethod;
import com.app.TechBazaar.Model.Products;
import com.app.TechBazaar.Model.Users;

import jakarta.mail.internet.MimeMessage;

@Service
public class SendEmailService {

	@Autowired
	private JavaMailSender mailSender;
	
	public void sendRegistrationOTP(Users users, String otp) {
		String subject= "Registraction otp for tech bazaar";
		//String message= "Hello"+ users.getName()+ "\nYour registration otp is "+ otp + "\nEnter your otp to complete your registration ,\nOTP will be expired in next five minutes";
		
		String message = "<!DOCTYPE html>"
			    + "<html>"
			    + "<head>"
			    + "<meta charset='UTF-8'>"
			    + "<title>Registration OTP</title>"
			    + "</head>"
			    + "<body style='font-family: Arial, sans-serif; background-color: #f5f5f5; padding: 20px;'>"
			    + "<div style='max-width: 600px; margin: auto; background: #ffffff; padding: 30px; border-radius: 10px; box-shadow: 0 2px 8px rgba(0,0,0,0.1);'>"
			    + "<h2 style='color: #1F2A44;'>Hello " + users.getName() + ",</h2>"
			    + "<p>Thank you for registering with <strong>TechBazaar</strong>.</p>"
			    + "<p>Your registration OTP is:</p>"
			    + "<h3 style='background: #f1f1f1; display: inline-block; padding: 10px 20px; border-radius: 5px; color: #333;'>"
			    + otp
			    + "</h3>"
			    + "<p style='margin-top: 20px;'>Please enter this OTP in the registration form to complete your signup. <strong>This OTP is valid for 5 minutes.</strong></p>"
			    + "<p>If you did not request this OTP, please ignore this email.</p>"
			    + "<hr style='border: none; border-top: 1px solid #eee;'>"
			    + "<p style='font-size: 12px; color: #999;'>TechBazaar &copy; 2026. All rights reserved.</p>"
			    + "</div>"
			    + "</body>"
			    + "</html>";
		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(mimeMessage,true);
			helper.setTo(users.getEmail());
			helper.setSubject(subject);
			helper.setText(message,true);
			mailSender.send(mimeMessage);
			
		} catch (Exception e) {
			throw new RuntimeException(e.getMessage());
		}
			
	}
	//Registration Successful
		public void sendRegistrationSuccessEmail(Users users,String  password) {
		    String subject = "Welcome to TechBazaar - Registration Successful";

		    String message = "<html>"
		            + "<body style='font-family: Arial, sans-serif; background:#f5f5f5; padding:20px;'>"
		            + "<div style='max-width:600px; margin:auto; background:#fff; padding:30px; border-radius:10px; text-align:center;'>"
		            + "<h2 style='color:#007BFF;'>Welcome " + users.getName() + "!</h2>"
		            + "<p>Your " + users.getPassword() + " account has been <strong>successfully created</strong> at TechBazaar.</p>"
		            + "<p>You can now login using your registered email: <strong>" + users.getEmail() + "</strong></p>"
		            + "<p>Start exploring and enjoy shopping/selling with us!</p>"
		            + "<hr style='border:none; border-top:1px solid #eee;'>"
		            + "<p style='font-size:12px;color:#999;'>TechBazaar &copy; 2026. All rights reserved.</p>"
		            + "</div>"
		            + "</body></html>";

		    try {
		        MimeMessage mimeMessage = mailSender.createMimeMessage();
		        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);
		        helper.setTo(users.getEmail());
		        helper.setSubject(subject);
		        helper.setText(message, true); // HTML content
		        mailSender.send(mimeMessage);
		    } catch (Exception e) {
		        throw new RuntimeException("Failed to send registration email: " + e.getMessage());
		    }
		}
	
		//order confirm successfully
		public void sendOrderConfirmation(Orders order, Users users, Products product) {
			String subject = "Order Confirmed - TechBazaar";

			String message = "<html>"
			    + "<body style='font-family: Arial, sans-serif; background:#f5f5f5; padding:20px;'>"
			    + "<div style='max-width:600px; margin:auto; background:#fff; padding:30px; border-radius:10px; text-align:center;'>"
			    + "<h2 style='color:#007BFF;'>Hello " + order.getUser().getName() + ",</h2>"
			    + "<p>Your order <strong>#" + order.getId() + "</strong> has been <strong>confirmed</strong> by the seller.</p>"
			    + "<p>Items in your order:</p>"
			    + "<ul style='text-align:left; display:inline-block;'>";

			Products p = order.getProduct();
			message += "<li>" + p.getProductName() + " - Qty: " + p.getQuantityAvailable() + "</li>";

			message += "</ul>"
			    + "<p>We will notify you when your order is shipped.</p>"
			    + "<hr style='border:none; border-top:1px solid #eee;'>"
			    + "<p style='font-size:12px;color:#999;'>TechBazaar &copy; 2026. All rights reserved.</p>"
			    + "</div>"
			    + "</body></html>";
			
			
			try {
				MimeMessage mimeMessage = mailSender.createMimeMessage();
				MimeMessageHelper helper = new MimeMessageHelper(mimeMessage,true);
				helper.setTo(users.getEmail());
				helper.setSubject(subject);
				helper.setText(message,true);
				mailSender.send(mimeMessage);
				
			} catch (Exception e) {
				throw new RuntimeException(e.getMessage());
			}
			
		}
		
		//return request accept mail
		public void sendReturnRequestedNotification(Orders order, Users users) {
		    String subject = "Return Request Received - TechBazaar";

		    String message = "<html>"
		            + "<body style='font-family: Arial, sans-serif; background:#f5f5f5; padding:20px;'>"
		            + "<div style='max-width:600px; margin:auto; background:#fff; padding:30px; border-radius:10px; text-align:center;'>"
		            + "<h2 style='color:#ffc107;'>Hello " + users.getName() + ",</h2>"
		            + "<p>We have received your return request for order <strong>#" + order.getId() + "</strong>.</p>"
		            + "<p>Item:</p>"
		            + "<ul style='text-align:left; display:inline-block;'>";

		    // Single product (since order has one Products object)
		    Products p = order.getProduct();
		    message += "<li>" + p.getProductName() + " - Qty: " + p.getQuantityAvailable() + "</li>";

		    message += "</ul>"
		            + "<p>Our team will review your request and process the return shortly.</p>"
		            + "<p>Refund (if applicable) will be processed according to your payment method.</p>"
		            + "<hr style='border:none; border-top:1px solid #eee;'>"
		            + "<p style='font-size:12px;color:#999;'>TechBazaar &copy; 2026. All rights reserved.</p>"
		            + "</div>"
		            + "</body></html>";

		    try {
		        MimeMessage mimeMessage = mailSender.createMimeMessage();
		        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);
		        helper.setTo(users.getEmail());
		        helper.setSubject(subject);
		        helper.setText(message, true); // HTML content
		        mailSender.send(mimeMessage);
		    } catch (Exception e) {
		        throw new RuntimeException("Failed to send return request email: " + e.getMessage());
		    }
		}
		
		// Order Cancellation Successfully
		public void sendOrderCancellationNotification(Orders order, Users users) {
		    String subject = "Order Cancelled Successfully - TechBazaar";

		    String message = "<html>"
		            + "<body style='font-family: Arial, sans-serif; background:#f5f5f5; padding:20px;'>"
		            + "<div style='max-width:600px; margin:auto; background:#fff; padding:30px; border-radius:10px; text-align:center;'>"
		            + "<h2 style='color:#dc3545;'>Hello " + users.getName() + ",</h2>"
		            + "<p>Your order <strong>#" + order.getId() + "</strong> has been <strong>successfully cancelled</strong>.</p>"
		            + "<p>Cancelled item:</p>"
		            + "<ul style='text-align:left; display:inline-block;'>";

		    // Single product (since order has one Products object)
		    Products p = order.getProduct();
		    message += "<li>" + p.getProductName() + " - Qty: " + p.getQuantityAvailable() + "</li>";

		    message += "</ul>";

		    // Add refund info if online payment
		    if(order.getPaymentMethod().equals(PaymentMethod.ONLINE)) {
		        message += "<p>Your payment has been <strong>refunded</strong> to your original payment method.</p>";
		    }

		    message += "<p>If you have any questions, contact our support team.</p>"
		            + "<hr style='border:none; border-top:1px solid #eee;'>"
		            + "<p style='font-size:12px;color:#999;'>TechBazaar &copy; 2026. All rights reserved.</p>"
		            + "</div>"
		            + "</body></html>";

		    try {
		        MimeMessage mimeMessage = mailSender.createMimeMessage();
		        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);
		        helper.setTo(users.getEmail());
		        helper.setSubject(subject);
		        helper.setText(message, true); // HTML content
		        mailSender.send(mimeMessage);
		    } catch (Exception e) {
		        throw new RuntimeException("Failed to send order cancellation email: " + e.getMessage());
		    }
		}
		
		//order successfully delivered
		public void sendOrderDeliveredNotification(Orders order, Users users) {
		    String subject = "Your Order Has Been Delivered - TechBazaar";

		    String message = "<html>"
		            + "<body style='font-family: Arial, sans-serif; background:#f5f5f5; padding:20px;'>"
		            + "<div style='max-width:600px; margin:auto; background:#fff; padding:30px; border-radius:10px; text-align:center;'>"
		            + "<h2 style='color:#28a745;'>Congratulations " + users.getName() + "!</h2>"
		            + "<p>Your order <strong>#" + order.getId() + "</strong> has been <strong>successfully delivered</strong>.</p>"
		            + "<p>Delivered items:</p>"
		            + "<ul style='text-align:left; display:inline-block;'>";

		    // Single product (since order has one Products object)
		    Products p = order.getProduct();
		    message += "<li>" + p.getProductName() + " - Qty: " + p.getQuantityAvailable() + "</li>";

		    message += "</ul>"
		            + "<p>Thank you for shopping with TechBazaar! We hope you enjoy your purchase.</p>"
		            + "<p>If you have any questions, feel free to contact our support team.</p>"
		            + "<hr style='border:none; border-top:1px solid #eee;'>"
		            + "<p style='font-size:12px;color:#999;'>TechBazaar &copy; 2026. All rights reserved.</p>"
		            + "</div>"
		            + "</body></html>";

		    // Send email using MimeMessage
		    try {
		        MimeMessage mimeMessage = mailSender.createMimeMessage();
		        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);
		        helper.setTo(users.getEmail());
		        helper.setSubject(subject);
		        helper.setText(message, true); // HTML content
		        mailSender.send(mimeMessage);
		    } catch (Exception e) {
		        throw new RuntimeException("Failed to send delivery email: " + e.getMessage());
		    }
		}	
}

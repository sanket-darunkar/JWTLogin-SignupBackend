package com.basicauth.jwtauth.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Async
    public void sendOtp(String to, String otp) {

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(to);
            helper.setSubject("🔐 Verify Your Login – OTP Inside");

            String htmlContent =
                    """
                    <div style="font-family: Arial, sans-serif; background-color:#f4f6f8; padding:20px;">
                        <div style="max-width:600px; margin:auto; background:#ffffff; border-radius:10px; overflow:hidden;">
                            
                            <!-- HEADER IMAGE -->
                            <div style="text-align:center;">
                                <img src="https://images.unsplash.com/photo-1522202176988-66273c2fd55f"
                                     alt="Welcome"
                                     style="width:100%; height:220px; object-fit:cover;">
                            </div>

                            <!-- BODY -->
                            <div style="padding:30px; text-align:center;">
                                <h2 style="color:#1f2937;">Welcome 👋</h2>

                                <p style="color:#4b5563; font-size:16px;">
                                    You’re just one step away from exploring our amazing application 🚀
                                </p>

                                <p style="margin-top:25px; font-size:18px; color:#111827;">
                                    Your One-Time Password (OTP)
                                </p>

                                <!-- OTP BOX -->
                                <div style="
                                    margin:20px auto;
                                    padding:15px;
                                    width:200px;
                                    font-size:28px;
                                    font-weight:bold;
                                    letter-spacing:6px;
                                    color:#2563eb;
                                    border:2px dashed #2563eb;
                                    border-radius:8px;
                                ">
                                    """ + otp + """
                                </div>

                                <p style="color:#6b7280; font-size:14px;">
                                    ⏳ This OTP is valid for <b>5 minutes</b> only.
                                </p>

                                <p style="color:#9ca3af; font-size:13px; margin-top:30px;">
                                    If you did not request this login, please ignore this email.
                                </p>

                                <p style="margin-top:25px; color:#374151;">
                                    Happy Exploring 😊<br/>
                                    <b>Team SANKET...!</b>
                                </p>
                            </div>
                        </div>
                    </div>
                    """;

            helper.setText(htmlContent, true);
            mailSender.send(message);

        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send OTP email", e);
        }
    }
}

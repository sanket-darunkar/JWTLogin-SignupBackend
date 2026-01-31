package com.basicauth.jwtauth.Controller;

import com.basicauth.jwtauth.Dto.LoginRequest;
import com.basicauth.jwtauth.Dto.OtpRequest;
import com.basicauth.jwtauth.Dto.SignupRequest;
import com.basicauth.jwtauth.Entity.Admin;
import com.basicauth.jwtauth.Entity.LoginOtp;
import com.basicauth.jwtauth.Entity.User;
import com.basicauth.jwtauth.Repository.AdminRepository;
import com.basicauth.jwtauth.Repository.LoginOtpRepository;
import com.basicauth.jwtauth.Repository.UserRepository;
import com.basicauth.jwtauth.Util.JwtUtil;
import com.basicauth.jwtauth.Util.OtpUtil;
import com.basicauth.jwtauth.service.EmailService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private OtpUtil otpUtil;

    @Autowired
    private LoginOtpRepository otpRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private JwtUtil jwtUtil;

    // ===================== SIGNUP =====================
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("Password and Confirm Password do not match");
        }

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setRole("STUDENT");
        user.setAddress(request.getAddress());

        userRepository.save(user);

        return ResponseEntity.ok("Student registered successfully");
    }

    // ===================== LOGIN (SEND OTP) =====================
    @PostMapping("/login")
    @Transactional
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {

        String email = loginRequest.getEmail();
        String loginAs = loginRequest.getLoginAs();

        // ✅ Always delete old OTPs first
        otpRepository.deleteByEmail(email);

        // ===== ADMIN =====
        if ("ADMIN".equalsIgnoreCase(loginAs)) {

            Admin admin = adminRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Admin not found"));

            if (!passwordEncoder.matches(loginRequest.getPassword(), admin.getPassword())) {
                throw new RuntimeException("Invalid admin credentials");
            }

            String otp = otpUtil.generateOtp();

            LoginOtp loginOtp = new LoginOtp();
            loginOtp.setEmail(email);
            loginOtp.setOtp(otp);
            loginOtp.setExpiryTime(LocalDateTime.now().plusMinutes(5));

            otpRepository.save(loginOtp);
            emailService.sendOtp(email, otp);

            return ResponseEntity.ok("OTP sent to admin email");
        }

        // ===== STUDENT =====
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        String otp = otpUtil.generateOtp();

        LoginOtp loginOtp = new LoginOtp();
        loginOtp.setEmail(email);
        loginOtp.setOtp(otp);
        loginOtp.setExpiryTime(LocalDateTime.now().plusMinutes(5));

        otpRepository.save(loginOtp);
        emailService.sendOtp(email, otp);

        return ResponseEntity.ok("OTP sent to email");
    }

    // ===================== VERIFY OTP =====================
    @PostMapping("/verify-otp")
    @Transactional
    public ResponseEntity<?> verifyOtp(@RequestBody OtpRequest request) {

        String email = request.getEmail();
        String role = request.getLoginAs();

        if (role == null || role.isBlank()) {
            throw new RuntimeException("Role is required");
        }

        role = role.toUpperCase(); // ✅ normalize

        LoginOtp savedOtp = otpRepository
                .findTopByEmailOrderByExpiryTimeDesc(email)
                .orElseThrow(() -> new RuntimeException("OTP expired or not found"));

        if (savedOtp.getExpiryTime().isBefore(LocalDateTime.now())) {
            otpRepository.deleteByEmail(email);
            throw new RuntimeException("OTP expired");
        }

        if (!savedOtp.getOtp().equals(request.getOtp())) {
            throw new RuntimeException("Invalid OTP");
        }

        if ("ADMIN".equals(role)) {
            adminRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Admin not found"));
        } else if ("STUDENT".equals(role)) {
            userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));
        } else {
            throw new RuntimeException("Invalid role: " + role);
        }

        String token = jwtUtil.generateToken(email, role);

        otpRepository.deleteByEmail(email);

        return ResponseEntity.ok(token);
    }

    //ReSend OTP
    @PostMapping("/resend-otp")
    @Transactional
    public ResponseEntity<?> resendOtp(@RequestBody OtpRequest request) {

        String email = request.getEmail();
        String loginAs = request.getLoginAs();

        // delete old OTPs
        otpRepository.deleteByEmail(email);

        // validate user/admin
        if ("ADMIN".equalsIgnoreCase(loginAs)) {
            adminRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Admin not found"));
        } else {
            userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));
        }

        // generate new OTP
        String otp = otpUtil.generateOtp();

        LoginOtp loginOtp = new LoginOtp();
        loginOtp.setEmail(email);
        loginOtp.setOtp(otp);
        loginOtp.setExpiryTime(LocalDateTime.now().plusMinutes(5));

        otpRepository.save(loginOtp);
        emailService.sendOtp(email, otp);

        return ResponseEntity.ok("OTP resent successfully");
    }



}

package com.basicauth.jwtauth.Repository;

import com.basicauth.jwtauth.Entity.LoginOtp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface LoginOtpRepository extends JpaRepository<LoginOtp, Long> {

    // ✅ Always fetch latest OTP
    Optional<LoginOtp> findTopByEmailOrderByExpiryTimeDesc(String email);

    // ✅ Delete all OTPs for an email (safe cleanup)
    @Transactional
    @Modifying
    void deleteByEmail(String email);
}

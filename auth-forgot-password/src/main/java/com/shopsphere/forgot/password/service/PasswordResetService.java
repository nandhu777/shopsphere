package com.shopsphere.forgot.password.service;


import com.shopsphere.auth.entity.User;
import com.shopsphere.forgot.password.dto.ApiResponse;
import com.shopsphere.forgot.password.dto.ResetPasswordRequest;
import com.shopsphere.forgot.password.entity.PasswordResetToken;
import com.shopsphere.forgot.password.repository.PasswordResetTokenRepository;
import com.shopsphere.forgot.password.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class PasswordResetService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.reset.base-url}")
    private String resetBaseUrl;

    public PasswordResetService(UserAccountRepository userAccountRepository,
                                PasswordResetTokenRepository passwordResetTokenRepository,
                                EmailService emailService,
                                PasswordEncoder passwordEncoder) {
        this.userAccountRepository = userAccountRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public ApiResponse sendResetLink(String email) {
        Optional<User> optionalUser = userAccountRepository.findByEmail(email);

        // Never reveal whether email exists
        if (optionalUser.isEmpty()) {
            return new ApiResponse(true,
                    "If an account exists for this email, a password reset link has been sent.");
        }

        User user = optionalUser.get();

        // remove old tokens for same user
        passwordResetTokenRepository.deleteByUser(user);

        String rawToken = UUID.randomUUID().toString();

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(rawToken);
        resetToken.setUser(user);
        resetToken.setExpiryDate(LocalDateTime.now().plusMinutes(30));
        resetToken.setUsed(false);

        passwordResetTokenRepository.save(resetToken);

        String resetUrl = resetBaseUrl + "?token=" + rawToken;
        emailService.sendPasswordResetEmail(user.getEmail(), resetUrl);

        return new ApiResponse(true,
                "If an account exists for this email, a password reset link has been sent.");
    }

    public ApiResponse validateToken(String token) {
        Optional<PasswordResetToken> optionalToken = passwordResetTokenRepository.findByToken(token);

        if (optionalToken.isEmpty()) {
            return new ApiResponse(false, "Invalid token");
        }

        PasswordResetToken resetToken = optionalToken.get();

        if (resetToken.isUsed()) {
            return new ApiResponse(false, "Token already used");
        }

        if (resetToken.isExpired()) {
            return new ApiResponse(false, "Token expired");
        }

        return new ApiResponse(true, "Token is valid");
    }

    @Transactional
    public ApiResponse resetPassword(ResetPasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            return new ApiResponse(false, "New password and confirm password do not match");
        }

        Optional<PasswordResetToken> optionalToken =
                passwordResetTokenRepository.findByToken(request.getToken());

        if (optionalToken.isEmpty()) {
            return new ApiResponse(false, "Invalid token");
        }

        PasswordResetToken resetToken = optionalToken.get();

        if (resetToken.isUsed()) {
            return new ApiResponse(false, "Token already used");
        }

        if (resetToken.isExpired()) {
            return new ApiResponse(false, "Token expired");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userAccountRepository.save(user);

        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);

        return new ApiResponse(true, "Password reset successful");
    }
}
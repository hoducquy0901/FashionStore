package com.fashionstore.service;

import com.fashionstore.entity.PasswordResetToken;
import com.fashionstore.entity.User;
import com.fashionstore.repository.PasswordResetTokenRepository;
import com.fashionstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

@Service
public class PasswordResetService {
    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${spring.mail.username:}")
    private String mailUsername;

    public PasswordResetService(UserRepository userRepository, PasswordResetTokenRepository tokenRepository,
                                PasswordEncoder passwordEncoder, JavaMailSender mailSender) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
    }

    @Transactional
    public void sendOtp(String email) {
        Optional<User> match = userRepository.findByEmail(email.trim().toLowerCase())
                .filter(user -> "ACTIVE".equalsIgnoreCase(user.getStatus()));
        if (match.isEmpty()) return;
        if (mailUsername == null || mailUsername.isBlank()) {
            throw new IllegalStateException("Email gửi OTP chưa được cấu hình");
        }

        User user = match.get();
        LocalDateTime now = LocalDateTime.now();
        List<PasswordResetToken> activeTokens = tokenRepository.findByUserIdAndUsedAtIsNull(user.getUserId());
        activeTokens.forEach(token -> token.setUsedAt(now));
        tokenRepository.saveAll(activeTokens);

        String otp = String.format("%06d", secureRandom.nextInt(1_000_000));
        PasswordResetToken token = new PasswordResetToken();
        token.setUserId(user.getUserId());
        token.setToken(hash(otp));
        token.setExpiresAt(now.plusMinutes(10));
        tokenRepository.save(token);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailUsername);
        message.setTo(user.getEmail());
        message.setSubject("Mã OTP đặt lại mật khẩu FashionStore");
        message.setText("Mã OTP đặt lại mật khẩu của bạn là " + otp
                + ". Mã có hiệu lực trong 10 phút. Không chia sẻ mã này với bất kỳ ai.");
        mailSender.send(message);
    }

    @Transactional(readOnly = true)
    public Optional<Long> verifyOtp(String email, String otp) {
        String digest = hash(otp == null ? "" : otp.trim());
        return tokenRepository.findByToken(digest)
                .filter(token -> token.getUsedAt() == null && token.getExpiresAt().isAfter(LocalDateTime.now()))
                .filter(token -> userRepository.findById(token.getUserId())
                        .filter(user -> user.getEmail().equalsIgnoreCase(email)
                                && "ACTIVE".equalsIgnoreCase(user.getStatus())).isPresent())
                .map(PasswordResetToken::getTokenId);
    }

    @Transactional
    public boolean updatePassword(Long tokenId, String password) {
        Optional<PasswordResetToken> found = tokenRepository.findById(tokenId);
        if (found.isEmpty()) return false;
        PasswordResetToken token = found.get();
        LocalDateTime now = LocalDateTime.now();
        if (token.getUsedAt() != null || !token.getExpiresAt().isAfter(now)) return false;
        Optional<User> user = userRepository.findById(token.getUserId())
                .filter(account -> "ACTIVE".equalsIgnoreCase(account.getStatus()));
        if (user.isEmpty()) return false;
        user.get().setPassword(passwordEncoder.encode(password));
        token.setUsedAt(now);
        userRepository.save(user.get());
        tokenRepository.save(token);
        return true;
    }

    private String hash(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Không thể xử lý mã xác thực", ex);
        }
    }
}

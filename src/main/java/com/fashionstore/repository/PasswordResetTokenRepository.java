package com.fashionstore.repository;

import com.fashionstore.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    List<PasswordResetToken> findByUserIdAndUsedAtIsNull(Integer userId);
    Optional<PasswordResetToken> findByToken(String token);
}

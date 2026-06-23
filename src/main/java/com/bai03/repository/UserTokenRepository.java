package com.bai03.repository;

import com.bai03.entity.AppUser;
import com.bai03.entity.UserToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserTokenRepository extends JpaRepository<UserToken, Long> {
    Optional<UserToken> findByRefreshToken(String refreshToken);
    List<UserToken> findAllByUserAndIsRevokedFalseAndIsExpiredFalse(AppUser user);
    boolean existsByUserAndIsRevokedFalse(AppUser user);
}

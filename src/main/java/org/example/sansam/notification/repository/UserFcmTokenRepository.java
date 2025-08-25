package org.example.sansam.notification.repository;

import org.example.sansam.notification.domain.UserFcmToken;
import org.example.sansam.user.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserFcmTokenRepository extends JpaRepository<UserFcmToken, Long> {
    boolean existsByUserAndFcmToken(User user, String fcmToken);

    List<UserFcmToken> findAllByUserId(Long userId);
}

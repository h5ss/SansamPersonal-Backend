package org.example.sansam.notification.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.sansam.user.domain.User;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_fcm_token", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "fcm_token"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserFcmToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_fcm_token_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable=false)
    private User user;

    @Column(name = "fcm_token",length=512, nullable=false)
    private String fcmToken;

    private final LocalDateTime createdAt = LocalDateTime.now();

    public UserFcmToken(User user, String fcmToken) {
    }

}

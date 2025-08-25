package org.example.sansam.notification.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import lombok.extern.log4j.Log4j2;
import org.example.sansam.notification.domain.UserFcmToken;
import org.example.sansam.notification.repository.UserFcmTokenRepository;
import org.example.sansam.notification.service.NotificationService;
import org.example.sansam.user.domain.User;
import org.example.sansam.user.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/notifications")
@Log4j2
@Tag(name = "Notifications", description = "FCM 구독 API")
public class FcmController {

    private final UserRepository userRepository;
    private final UserFcmTokenRepository userFcmTokenRepository;

    @PostMapping("/register/fcm")
    public ResponseEntity<Void> registerFcmToken(@RequestBody Map<String, String> body, @AuthenticationPrincipal CustomUserDetails userDetails) {
        String fcmToken = body.get("fcmToken");
        Long userId = userDetails.getId();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        boolean exists = userFcmTokenRepository.existsByUserAndFcmToken(user, fcmToken);
        if (!exists) {
            UserFcmToken tokenEntity = new UserFcmToken(user, fcmToken);
            userFcmTokenRepository.save(tokenEntity);
        }
        return ResponseEntity.ok().build();
    }
}

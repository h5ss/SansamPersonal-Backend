package org.example.sansam.notification.infra;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.example.sansam.notification.domain.UserFcmToken;
import org.example.sansam.notification.repository.UserFcmTokenRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Log4j2
@Component
@RequiredArgsConstructor
@Profile({"local", "test"})
public class FcmProvider implements PushProvider{
    private static final String TOKEN_NOT_REGISTERED = "registration-token-not-registered";

    private final UserFcmTokenRepository userFcmTokenRepository;

    @Override
    public void push(Long userId, String eventName, String payloadJson) {
        // TODO: userId -> fcmToken 조회 (DB 필요)
        List<UserFcmToken> tokens = userFcmTokenRepository.findAllByUserId(userId);

        for (UserFcmToken token : tokens) {

            Message message = Message.builder()
                    .setToken(token.getFcmToken())
                    .putData("event", eventName)
                    .putData("payload", payloadJson)
                    .build();

            try {
                String response = FirebaseMessaging.getInstance().send(message);
                log.info("FCM push 성공 userId={}, response={}", userId, response);
            } catch (FirebaseMessagingException e) {
                log.error("FCM push 실패 userId={}, event={}, errorCode={}", userId, eventName, e.getErrorCode(), e);

                if (TOKEN_NOT_REGISTERED.equals(e.getErrorCode())) {
                    userFcmTokenRepository.delete(token);
                }
            }
        }


    }

    @Override
    public void broadcast(String eventName, String payloadJson) {
        Message message = Message.builder()
                .setTopic("all-users")
                .putData("event", eventName)
                .putData("payload", payloadJson)
                .build();

        try {
            FirebaseMessaging.getInstance().send(message);
            log.info("FCM broadcast 성공 eventName={}, payload={}", eventName, payloadJson);
        }catch (FirebaseMessagingException e){
            log.error("FCM broadcast 실패 eventName={}, payload={}", eventName, payloadJson, e);
        }
    }
}

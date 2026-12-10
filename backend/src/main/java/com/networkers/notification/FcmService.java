package com.networkers.notification;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.AndroidConfig;
import com.google.firebase.messaging.AndroidNotification;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.MessagingErrorCode;
import com.google.firebase.messaging.MulticastMessage;
import com.google.firebase.messaging.BatchResponse;
import com.google.firebase.messaging.SendResponse;
import com.networkers.user.User;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class FcmService {
    private static final Logger log = LoggerFactory.getLogger(FcmService.class);
    private final FcmDeviceTokenRepository tokens;
    private final ObjectMapper json;
    private final String projectId;
    private final String credentialsBase64;
    private FirebaseApp app;

    public FcmService(FcmDeviceTokenRepository tokens, ObjectMapper json,
            @Value("${app.firebase.project-id:networkers-family}") String projectId,
            @Value("${app.firebase.credentials-base64:}") String credentialsBase64) {
        this.tokens = tokens; this.json = json; this.projectId = projectId; this.credentialsBase64 = credentialsBase64;
    }

    @PostConstruct
    void initialize() {
        if (credentialsBase64 == null || credentialsBase64.isBlank()) {
            log.info("FCM is disabled: FIREBASE_CREDENTIALS_BASE64 is not configured");
            return;
        }
        try {
            byte[] credentials = Base64.getDecoder().decode(credentialsBase64.trim());
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(new ByteArrayInputStream(credentials)))
                    .setProjectId(projectId)
                    .build();
            app = FirebaseApp.getApps().stream().filter(existing -> existing.getName().equals("networkers-fcm"))
                    .findFirst().orElseGet(() -> FirebaseApp.initializeApp(options, "networkers-fcm"));
            log.info("FCM initialized for project {}", projectId);
        } catch (Exception e) {
            throw new IllegalStateException("FIREBASE_CREDENTIALS_BASE64 is invalid; FCM cannot start", e);
        }
    }

    public boolean configured() { return app != null; }

    public void send(User user, String title, String body, String actionUrl, Long notificationId) {
        if (!configured()) return;
        List<FcmDeviceToken> registered = tokens.findByUser(user);
        if (registered.isEmpty()) return;
        Map<String, String> data;
        try {
            data = Map.of("title", title, "body", body, "actionUrl", actionUrl,
                    "notificationId", String.valueOf(notificationId), "type", "notification");
            // Validate data is JSON-safe and retain a predictable string data payload.
            json.writeValueAsString(data);
        } catch (Exception e) {
            log.warn("Could not encode FCM payload for user {}", user.getId(), e);
            return;
        }
        for (int start = 0; start < registered.size(); start += 500) {
            List<FcmDeviceToken> batch = registered.subList(start, Math.min(start + 500, registered.size()));
            MulticastMessage message = MulticastMessage.builder()
                    .addAllTokens(batch.stream().map(FcmDeviceToken::getToken).collect(Collectors.toList()))
                    .putAllData(data)
                    .setAndroidConfig(AndroidConfig.builder().setPriority(AndroidConfig.Priority.HIGH)
                            .setNotification(AndroidNotification.builder().setChannelId("networkers_notifications").build()).build())
                    .build();
            try {
                BatchResponse response = FirebaseMessaging.getInstance(app).sendEachForMulticast(message);
                List<SendResponse> results = response.getResponses();
                for (int i = 0; i < results.size(); i++) {
                    if (results.get(i).isSuccessful()) continue;
                    Exception error = results.get(i).getException();
                    if (error != null && error instanceof com.google.firebase.messaging.FirebaseMessagingException fme
                            && (fme.getMessagingErrorCode() == MessagingErrorCode.UNREGISTERED
                            || fme.getMessagingErrorCode() == MessagingErrorCode.INVALID_ARGUMENT)) {
                        tokens.delete(batch.get(i));
                    } else {
                        log.warn("FCM delivery failed for user {} (token index {})", user.getId(), i, error);
                    }
                }
            } catch (Exception e) {
                // A push delivery failure must not roll back the persisted in-app notification.
                log.warn("FCM batch delivery failed for user {}", user.getId(), e);
            }
        }
    }
}

package com.networkers.notification;

import com.networkers.user.User;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    private final NotificationRepository notifications;
    private final WebPushService push;
    private final FcmService fcm;
    public NotificationService(NotificationRepository notifications, WebPushService push, FcmService fcm) { this.notifications = notifications; this.push = push; this.fcm = fcm; }
    public void notify(User user, String title, String message) {
        notify(user, title, message, "/notifications");
    }
    public void notify(User user, String title, String message, String url) {
        Notification n = new Notification();
        n.setUser(user);
        n.setTitle(title);
        n.setMessage(message);
        n.setActionUrl(url);
        n = notifications.save(n);
        push.send(user,title,message,url);
        fcm.send(user, title, message, url, n.getId());
    }
}

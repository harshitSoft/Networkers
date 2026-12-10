package com.networkers.notification;

import com.networkers.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FcmDeviceTokenRepository extends JpaRepository<FcmDeviceToken, Long> {
    List<FcmDeviceToken> findByUser(User user);
    Optional<FcmDeviceToken> findByToken(String token);
    void deleteByToken(String token);
}

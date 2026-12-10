package com.networkers.appversion;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AppVersionConfigRepository extends JpaRepository<AppVersionConfig, Long> {
    Optional<AppVersionConfig> findByPlatform(String platform);
    Optional<AppVersionConfig> findByPlatformAndActiveTrue(String platform);
}

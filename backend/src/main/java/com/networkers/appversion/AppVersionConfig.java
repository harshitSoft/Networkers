package com.networkers.appversion;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "app_version_configs", uniqueConstraints = @UniqueConstraint(name = "uk_app_version_platform", columnNames = "platform"), indexes = @Index(name = "idx_app_version_active", columnList = "platform, active"))
public class AppVersionConfig {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 16) private String platform = "ANDROID";
    @Column(nullable = false, length = 32) private String latestVersion;
    @Column(nullable = false) private Integer latestVersionCode;
    @Column(nullable = false, length = 512) private String playStoreUrl;
    @Column(nullable = false, length = 500) private String updateMessage;
    @Column(nullable = false) private boolean active;
    @Column(nullable = false, updatable = false) private LocalDateTime createdAt;
    @Column(nullable = false) private LocalDateTime updatedAt;
    @PrePersist void create() { createdAt = updatedAt = LocalDateTime.now(); }
    @PreUpdate void update() { updatedAt = LocalDateTime.now(); }
    public Long getId(){return id;} public String getPlatform(){return platform;} public void setPlatform(String v){platform=v;}
    public String getLatestVersion(){return latestVersion;} public void setLatestVersion(String v){latestVersion=v;}
    public Integer getLatestVersionCode(){return latestVersionCode;} public void setLatestVersionCode(Integer v){latestVersionCode=v;}
    public String getPlayStoreUrl(){return playStoreUrl;} public void setPlayStoreUrl(String v){playStoreUrl=v;}
    public String getUpdateMessage(){return updateMessage;} public void setUpdateMessage(String v){updateMessage=v;}
    public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
}

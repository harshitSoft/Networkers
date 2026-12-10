package com.networkers.appversion;

public record AppVersionView(String platform, String latestVersion, Integer latestVersionCode,
                             String playStoreUrl, String updateMessage, boolean active) {
    static AppVersionView from(AppVersionConfig config) {
        return new AppVersionView(config.getPlatform(), config.getLatestVersion(), config.getLatestVersionCode(),
                config.getPlayStoreUrl(), config.getUpdateMessage(), config.isActive());
    }
}

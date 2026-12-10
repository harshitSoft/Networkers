package com.networkers.appversion;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.net.URI;

@Service
public class AppVersionService {
    private static final String PLATFORM = "ANDROID";
    private final AppVersionConfigRepository repository;
    public AppVersionService(AppVersionConfigRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public AndroidAppVersionResponse checkAndroid(String installedCodeHeader) {
        var config = repository.findByPlatformAndActiveTrue(PLATFORM);
        if (config.isEmpty()) return new AndroidAppVersionResponse(PLATFORM, null, null, null, false,
                "App version information is temporarily unavailable.", false);
        AppVersionConfig current = config.get();
        Integer installed = parseInstalledCode(installedCodeHeader);
        return new AndroidAppVersionResponse(PLATFORM, current.getLatestVersion(), current.getLatestVersionCode(),
                current.getPlayStoreUrl(), installed == null || current.getLatestVersionCode() > installed,
                current.getUpdateMessage(), installed != null);
    }

    @Transactional(readOnly = true)
    public AppVersionView getAndroid() {
        return repository.findByPlatform(PLATFORM).map(AppVersionView::from)
                .orElseThrow(() -> new EntityNotFoundException("Android app version has not been configured"));
    }

    @Transactional
    public AppVersionView updateAndroid(AppVersionUpdateRequest request) {
        validatePlayStoreUrl(request.playStoreUrl());
        AppVersionConfig config = repository.findByPlatform(PLATFORM).orElseGet(AppVersionConfig::new);
        if (config.getLatestVersionCode() != null && request.latestVersionCode() < config.getLatestVersionCode()) {
            throw new IllegalArgumentException("Latest version code cannot be lower than the currently configured version code");
        }
        config.setPlatform(PLATFORM);
        config.setLatestVersion(request.latestVersion().trim());
        config.setLatestVersionCode(request.latestVersionCode());
        config.setPlayStoreUrl(request.playStoreUrl().trim());
        config.setUpdateMessage(request.updateMessage().trim());
        config.setActive(request.active());
        return AppVersionView.from(repository.save(config));
    }

    static Integer parseInstalledCode(String header) {
        if (header == null || header.isBlank()) return null;
        try { int value = Integer.parseInt(header.trim()); return value > 0 ? value : null; }
        catch (NumberFormatException ignored) { return null; }
    }

    private void validatePlayStoreUrl(String value) {
        try {
            URI uri = URI.create(value.trim());
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null
                    || !"play.google.com".equalsIgnoreCase(uri.getHost())
                    || !"/store/apps/details".equals(uri.getPath())
                    || uri.getRawQuery() == null || !uri.getRawQuery().matches("(^|&)id=[A-Za-z0-9_.]+(&|$).*")) {
                throw new IllegalArgumentException("Play Store URL must be a valid HTTPS Google Play listing URL");
            }
        } catch (IllegalArgumentException ex) {
            if ("Play Store URL must be a valid HTTPS Google Play listing URL".equals(ex.getMessage())) throw ex;
            throw new IllegalArgumentException("Play Store URL must be a valid HTTPS Google Play listing URL");
        }
    }
}

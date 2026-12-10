package com.networkers.appversion;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppVersionServiceTest {
    @Mock AppVersionConfigRepository repository;
    @InjectMocks AppVersionService service;

    private AppVersionConfig config(boolean active, int code) {
        AppVersionConfig value = new AppVersionConfig(); value.setPlatform("ANDROID"); value.setLatestVersion("1.2.0");
        value.setLatestVersionCode(code); value.setPlayStoreUrl("https://play.google.com/store/apps/details?id=com.example.app");
        value.setUpdateMessage("Update available"); value.setActive(active); return value;
    }

    @Test void newerInstalledVersionGetsNoUpdate() {
        when(repository.findByPlatformAndActiveTrue("ANDROID")).thenReturn(Optional.of(config(true, 12)));
        assertFalse(service.checkAndroid("13").updateAvailable());
        assertFalse(service.checkAndroid("12").updateAvailable());
        assertTrue(service.checkAndroid("11").updateAvailable());
    }
    @Test void missingOrInvalidCodeOffersUpdateButMarksStatusUnknown() {
        when(repository.findByPlatformAndActiveTrue("ANDROID")).thenReturn(Optional.of(config(true, 12)));
        for (String header : new String[]{null, "", "0", "bad", "2147483648"}) {
            var result = service.checkAndroid(header);
            assertTrue(result.updateAvailable()); assertFalse(result.updateStatusKnown());
            assertEquals(12, result.latestVersionCode());
        }
    }
    @Test void missingOrInactiveConfigurationIsSafe() {
        when(repository.findByPlatformAndActiveTrue("ANDROID")).thenReturn(Optional.empty());
        var response = service.checkAndroid("11");
        assertFalse(response.updateAvailable()); assertFalse(response.updateStatusKnown());
        assertNull(response.playStoreUrl());
    }
    @Test void rejectsInvalidPlayStoreUrl() {
        var request = new AppVersionUpdateRequest("1.2.0", 12, "http://example.com", "Update", true);
        assertThrows(IllegalArgumentException.class, () -> service.updateAndroid(request));
        verifyNoInteractions(repository);
    }
    @Test void rejectsDowngradeAndPersistsValidConfiguration() {
        when(repository.findByPlatform("ANDROID")).thenReturn(Optional.of(config(false, 12)));
        var downgrade = new AppVersionUpdateRequest("1.1.0", 11, "https://play.google.com/store/apps/details?id=com.example.app", "Update", true);
        assertThrows(IllegalArgumentException.class, () -> service.updateAndroid(downgrade));
        var valid = new AppVersionUpdateRequest("1.2.1", 13, "https://play.google.com/store/apps/details?id=com.example.app", "Update", true);
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
        assertEquals(13, service.updateAndroid(valid).latestVersionCode());
        verify(repository).save(any(AppVersionConfig.class));
    }
}

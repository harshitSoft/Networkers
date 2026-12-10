package com.networkers.appversion;

import jakarta.validation.constraints.*;

public record AppVersionUpdateRequest(
        @NotBlank(message = "Latest version is required")
        @Pattern(regexp = "^[0-9]+(?:\\.[0-9]+){1,3}(?:[-+][A-Za-z0-9.-]+)?$", message = "Latest version must be a semantic version such as 1.2.0")
        @Size(max = 32, message = "Latest version must be at most 32 characters") String latestVersion,
        @NotNull(message = "Latest version code is required") @Positive(message = "Latest version code must be a positive integer") Integer latestVersionCode,
        @NotBlank(message = "Play Store URL is required") @Size(max = 512, message = "Play Store URL must be at most 512 characters") String playStoreUrl,
        @NotBlank(message = "Update message is required") @Size(max = 500, message = "Update message must be at most 500 characters") String updateMessage,
        @NotNull(message = "Active status is required") Boolean active) {}

package com.networkers.appversion;

public record AndroidAppVersionResponse(String platform, String latestVersion, Integer latestVersionCode,
                                        String playStoreUrl, boolean updateAvailable, String message,
                                        boolean updateStatusKnown) {}

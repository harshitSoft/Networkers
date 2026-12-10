package com.networkers.appversion;

import com.networkers.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
public class AppVersionController {
    private final AppVersionService service;
    public AppVersionController(AppVersionService service) { this.service = service; }

    /** Public optional update check. A missing/invalid version code returns updateStatusKnown=false and offers the update safely. */
    @GetMapping("/api/app/version/android")
    public ApiResponse<AndroidAppVersionResponse> checkAndroid(@RequestHeader(name = "X-App-Version-Code", required = false) String installedCode) {
        return ApiResponse.ok("Android app version", service.checkAndroid(installedCode));
    }

    /** Read the current Android version configuration. Requires ADMIN or SUPER_ADMIN. */
    @GetMapping("/api/admin/app-version/android")
    public ApiResponse<AppVersionView> getAndroid() { return ApiResponse.ok("Android app version configuration", service.getAndroid()); }

    /** Create or update the Android version configuration. Version codes cannot be downgraded. */
    @PutMapping("/api/admin/app-version/android")
    public ApiResponse<AppVersionView> updateAndroid(@Valid @RequestBody AppVersionUpdateRequest request) {
        return ApiResponse.ok("Android app version configuration saved", service.updateAndroid(request));
    }
}

package com.dailylog.api.global.security;

import java.util.UUID;

public final class SecurityUtils {

    private SecurityUtils() {}

    public static UUID currentUserId() {
        // TODO: Extract authenticated userId from SecurityContext
        throw new UnsupportedOperationException("Not implemented yet");
    }
}

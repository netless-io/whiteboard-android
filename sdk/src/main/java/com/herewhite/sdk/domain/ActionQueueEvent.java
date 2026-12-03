package com.herewhite.sdk.domain;

import androidx.annotation.Nullable;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** Events from the local upload queue. Unknown reason values are preserved. */
public final class ActionQueueEvent {
    private ActionQueueEvent() {}

    public static final class Pressure {
        public final String status;
        public final long generation;
        public final long length;

        public Pressure(JsonObject event) {
            status = text(event, "status", true);
            generation = integer(event, "generation", true);
            length = integer(event, "length", true);
        }
    }

    public static final class Error {
        public final long generation;
        public final String reason;
        public final String message;
        @Nullable public final Long frameId;
        @Nullable public final Long requiredScopeCount;
        @Nullable public final Long availableScopeCount;
        @Nullable public final String networkState;

        public Error(JsonObject event) {
            generation = integer(event, "generation", true);
            reason = text(event, "reason", true);
            message = text(event, "message", true);
            frameId = integer(event, "frameId", false);
            requiredScopeCount = integer(event, "requiredScopeCount", false);
            availableScopeCount = integer(event, "availableScopeCount", false);
            networkState = text(event, "networkState", false);
        }
    }

    public static final class FrameResult {
        public final long generation;
        public final String status;
        public final String delivery;
        public final long timestamp;
        @Nullable public final Long frameId;
        @Nullable public final Long taskId;
        @Nullable public final String reason;
        @Nullable public final String networkState;
        @Nullable public final Boolean restored;

        public FrameResult(JsonObject event) {
            generation = integer(event, "generation", true);
            status = text(event, "status", true);
            delivery = text(event, "delivery", true);
            timestamp = integer(event, "timestamp", true);
            frameId = integer(event, "frameId", false);
            taskId = integer(event, "taskId", false);
            reason = text(event, "reason", false);
            networkState = text(event, "networkState", false);
            JsonElement value = event.get("restored");
            restored = value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()
                    ? value.getAsBoolean() : null;
        }
    }

    @Nullable
    private static String text(JsonObject event, String key, boolean required) {
        JsonElement value = event.get(key);
        if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
            return value.getAsString();
        }
        if (required) throw new IllegalArgumentException(key);
        return null;
    }

    @Nullable
    private static Long integer(JsonObject event, String key, boolean required) {
        JsonElement value = event.get(key);
        if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()) {
            try {
                long number = value.getAsBigDecimal().longValueExact();
                if (number >= 0 && number <= 9007199254740991L) return number;
            } catch (ArithmeticException | NumberFormatException ignored) {
                // Ignore malformed optional fields.
            }
        }
        if (required) throw new IllegalArgumentException(key);
        return null;
    }
}

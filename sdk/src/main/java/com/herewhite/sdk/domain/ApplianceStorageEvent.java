package com.herewhite.sdk.domain;

import androidx.annotation.Nullable;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Failures reported by the Appliance Plugin for the current Room. */
public final class ApplianceStorageEvent {
    private ApplianceStorageEvent() {}

    public static final class NoteDrainError {
        public final String reason;
        public final String kind;
        public final String stage;
        public final List<String> failureReasons;

        public NoteDrainError(JsonObject event) {
            reason = text(event, "reason", true);
            kind = text(event, "kind", true);
            stage = text(event, "stage", true);
            JsonElement entries = event.get("failureReasons");
            if (entries == null || !entries.isJsonArray()) throw new IllegalArgumentException("failureReasons");
            JsonArray array = entries.getAsJsonArray();
            List<String> reasons = new ArrayList<>(array.size());
            for (JsonElement entry : array) {
                if (!entry.isJsonPrimitive() || !entry.getAsJsonPrimitive().isString())
                    throw new IllegalArgumentException("failureReasons");
                reasons.add(entry.getAsString());
            }
            failureReasons = Collections.unmodifiableList(reasons);
        }
    }

    public static final class ViewStorageDeleteError {
        public final String viewId;
        public final String stage;
        public final String reason;
        @Nullable public final String delivery;

        public ViewStorageDeleteError(JsonObject event) {
            viewId = text(event, "viewId", true);
            stage = text(event, "stage", true);
            reason = text(event, "reason", true);
            delivery = text(event, "delivery", false);
        }
    }

    @Nullable
    private static String text(JsonObject event, String key, boolean required) {
        JsonElement value = event.get(key);
        if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString())
            return value.getAsString();
        if (required) throw new IllegalArgumentException(key);
        return null;
    }
}

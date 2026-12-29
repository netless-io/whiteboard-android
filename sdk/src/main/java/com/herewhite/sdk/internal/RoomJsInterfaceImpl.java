package com.herewhite.sdk.internal;
import com.herewhite.sdk.domain.ActionQueueEvent;
import com.herewhite.sdk.domain.ApplianceStorageEvent;
import com.herewhite.sdk.LifecycleHost;

import android.webkit.JavascriptInterface;

import androidx.annotation.Nullable;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.herewhite.sdk.domain.EventEntry;
import com.herewhite.sdk.domain.FrameError;
import com.herewhite.sdk.domain.RoomPhase;


// Created by buhe on 2018/8/12.

public class RoomJsInterfaceImpl {
    private LifecycleHost lifecycle;
    private final static Gson gson = new Gson();
    @Nullable
    private volatile RoomDelegate room;

    public RoomJsInterfaceImpl() {}
    public RoomJsInterfaceImpl(LifecycleHost lifecycle) { this.lifecycle = lifecycle; }

    public void setRoom(RoomDelegate room) {
        this.room = room;
    }


    @JavascriptInterface
    public void fireIllusionQueuePressure(Object input) {
        dispatchQueueEvent(input, ActionQueueEvent.Pressure::new, RoomDelegate::fireIllusionQueuePressure);
    }

    @JavascriptInterface
    public void fireActionQueueError(Object input) {
        dispatchQueueEvent(input, ActionQueueEvent.Error::new, RoomDelegate::fireActionQueueError);
    }

    @JavascriptInterface
    public void fireActionFrameResult(Object input) {
        dispatchQueueEvent(input, ActionQueueEvent.FrameResult::new, RoomDelegate::fireActionFrameResult);
    }

    @JavascriptInterface
    public void fireNoteDrainError(Object input) {
        dispatchQueueEvent(input, ApplianceStorageEvent.NoteDrainError::new, RoomDelegate::fireNoteDrainError);
    }

    @JavascriptInterface
    public void fireViewStorageDeleteError(Object input) {
        dispatchQueueEvent(input, ApplianceStorageEvent.ViewStorageDeleteError::new, RoomDelegate::fireViewStorageDeleteError);
    }

    private interface QueueParser<T> { T parse(JsonObject data); }
    private interface QueueDelivery<T> { void deliver(RoomDelegate room, T event); }

    private <T> void dispatchQueueEvent(Object input, QueueParser<T> parse, QueueDelivery<T> deliver) {
        final RoomDelegate destination = room;
        if (destination == null || lifecycle == null) return;
        Object args = lifecycle.unwrapRoomEvent(input);
        if (!(args instanceof String)) return;
        new JsCallWrapper(() -> deliver.deliver(destination, parse.parse(gson.fromJson((String) args, JsonObject.class))),
                "Invalid upload queue event").run();
    }

    @JavascriptInterface
    public void fireCanUndoStepsUpdate(Object input) {
        final RoomDelegate destination = room;
        Object scopedArgs = input;
        if (lifecycle != null) { scopedArgs = lifecycle.unwrap(input, true); if (scopedArgs == LifecycleHost.REJECTED) { return; } }
        final Object args = scopedArgs;
        if (destination != null) {
            destination.fireCanUndoStepsUpdate(Long.valueOf(String.valueOf(args)));
        }
    }

    @JavascriptInterface
    public void fireCanRedoStepsUpdate(Object input) {
        final RoomDelegate destination = room;
        Object scopedArgs = input;
        if (lifecycle != null) { scopedArgs = lifecycle.unwrap(input, true); if (scopedArgs == LifecycleHost.REJECTED) { return; } }
        final Object args = scopedArgs;
        if (destination != null) {
            destination.onCanRedoStepsUpdate(Long.valueOf(String.valueOf(args)));
        }
    }

    @JavascriptInterface
    public void fireMagixEvent(Object input) {
        final RoomDelegate destination = room;
        Object scopedArgs = input;
        if (lifecycle != null) { scopedArgs = lifecycle.unwrap(input, true); if (scopedArgs == LifecycleHost.REJECTED) { return; } }
        final Object args = scopedArgs;
        if (destination != null) {
            new JsCallWrapper(() -> {
                EventEntry eventEntry = gson.fromJson(String.valueOf(args), EventEntry.class);
                destination.fireMagixEvent(eventEntry);
            }, "An exception occurred while sending the event"
            ).run();
        }
    }

    @JavascriptInterface
    public void fireHighFrequencyEvent(Object input) {
        final RoomDelegate destination = room;
        Object scopedArgs = input;
        if (lifecycle != null) { scopedArgs = lifecycle.unwrap(input, true); if (scopedArgs == LifecycleHost.REJECTED) { return; } }
        final Object args = scopedArgs;
        if (destination != null) {
            new JsCallWrapper(() -> {
                EventEntry[] events = gson.fromJson(String.valueOf(args), EventEntry[].class);
                destination.fireHighFrequencyEvent(events);
            }, "An exception occurred while sending the event"
            ).run();
        }
    }

    @JavascriptInterface
    public void firePhaseChanged(Object input) {
        final RoomDelegate destination = room;
        Object scopedArgs = input;
        if (lifecycle != null) { scopedArgs = lifecycle.unwrap(input, true); if (scopedArgs == LifecycleHost.REJECTED) { return; } }
        final Object args = scopedArgs;
        if (destination != null) {
            new JsCallWrapper(() ->
                    destination.firePhaseChanged(RoomPhase.valueOf(String.valueOf(args))),
                    "An exception occurred while invoke onPhaseChanged method"
            ).run();
        }
    }

    @JavascriptInterface
    public void fireKickedWithReason(Object input) {
        final RoomDelegate destination = room;
        Object scopedArgs = input;
        if (lifecycle != null) { scopedArgs = lifecycle.unwrap(input, true); if (scopedArgs == LifecycleHost.REJECTED) { return; } }
        final Object args = scopedArgs;
        if (destination != null) {
            new JsCallWrapper(() ->
                    destination.fireKickedWithReason(String.valueOf(args)),
                    "An exception occurred while invoke onKickedWithReason method"
            ).run();
        }
    }

    @JavascriptInterface
    public void fireDisconnectWithError(Object input) {
        final RoomDelegate destination = room;
        Object scopedArgs = input;
        if (lifecycle != null) { scopedArgs = lifecycle.unwrap(input, true); if (scopedArgs == LifecycleHost.REJECTED) { return; } }
        final Object args = scopedArgs;
        if (destination != null) {
            new JsCallWrapper(() ->
                    destination.fireDisconnectWithError(new Exception(String.valueOf(args))),
                    "An exception occurred while invoke onDisconnectWithError method"
            ).run();
        }
    }

    @JavascriptInterface
    public void fireRoomStateChanged(Object input) {
        final RoomDelegate destination = room;
        Object scopedArgs = input;
        if (lifecycle != null) { scopedArgs = lifecycle.unwrap(input, true); if (scopedArgs == LifecycleHost.REJECTED) { return; } }
        final Object args = scopedArgs;
        if (destination != null) {
            destination.fireRoomStateChanged(String.valueOf(args));
        }
    }

    @JavascriptInterface
    public void fireCatchErrorWhenAppendFrame(Object input) {
        final RoomDelegate destination = room;
        Object scopedArgs = input;
        if (lifecycle != null) { scopedArgs = lifecycle.unwrap(input, true); if (scopedArgs == LifecycleHost.REJECTED) { return; } }
        final Object args = scopedArgs;
        if (destination != null) {
            new JsCallWrapper(() -> {
                FrameError frameError = gson.fromJson(String.valueOf(args), FrameError.class);
                destination.fireCatchErrorWhenAppendFrame(frameError.getUserId(), new Exception(frameError.getError()));
            }, "An exception occurred while invoke onCatchErrorWhenAppendFrame method"
            ).run();
        }
    }
}

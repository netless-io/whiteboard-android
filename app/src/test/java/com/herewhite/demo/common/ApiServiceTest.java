package com.herewhite.demo.common;

import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

import org.junit.Test;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class ApiServiceTest {
    @Test
    public void createRoomAndToken() throws Exception {
        String sdkToken = System.getenv("WHITEBOARD_TEST_SDK_TOKEN");
        assumeTrue("Live room creation requires WHITEBOARD_TEST_SDK_TOKEN",
                sdkToken != null && !sdkToken.isEmpty());
        CompletableFuture<String> future = new CompletableFuture<>();
        ApiService.createRoom(sdkToken, 100, "cn-hz", new ApiCallback<RoomCreationResult>() {
            @Override
            public void onSuccess(RoomCreationResult data) {
                ApiService.createRoomToken(sdkToken, data.uuid, "cn-hz", new ApiCallback<String>() {
                    @Override
                    public void onSuccess(String token) {
                        future.complete(token);
                    }

                    @Override
                    public void onFailure(String message) {
                        future.completeExceptionally(new AssertionError("Room token request failed"));
                    }
                });
            }

            @Override
            public void onFailure(String message) {
                future.completeExceptionally(new AssertionError("Room creation request failed"));
            }
        });

        String token = future.get(60, TimeUnit.SECONDS);
        assertTrue(token != null && !token.isEmpty());
    }
}

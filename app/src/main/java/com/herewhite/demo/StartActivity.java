package com.herewhite.demo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;

import com.herewhite.demo.common.SampleBaseActivity;
import com.herewhite.demo.test.window.WindowAppliancePluginActivity;

public class StartActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String roomUuid = getIntent().getStringExtra(SampleBaseActivity.EXTRA_ROOM_UUID);
        String roomToken = getIntent().getStringExtra(SampleBaseActivity.EXTRA_ROOM_TOKEN);
        if (roomUuid != null && !roomUuid.isEmpty()
                && roomToken != null && !roomToken.isEmpty()) {
            Intent intent = new Intent(this, WindowAppliancePluginActivity.class);
            intent.putExtra(SampleBaseActivity.EXTRA_ROOM_UUID, roomUuid);
            intent.putExtra(SampleBaseActivity.EXTRA_ROOM_TOKEN, roomToken);
            startActivity(intent);
            finish();
            return;
        }
        setContentView(R.layout.activity_start);
        setupDemoItems();
    }

    private void setupDemoItems() {
        LinearLayout container = findViewById(R.id.container);

        addMode(container, "单白板 · 关闭 Appliance", false, false);
        addMode(container, "单白板 · 开启 Appliance", false, true);
        addMode(container, "多窗口 · 关闭 Appliance", true, false);
        addMode(container, "多窗口 · 开启 Appliance", true, true);

        Button imageBitmapButton = getButton(getString(R.string.appliance_plugin_image_bitmap));
        imageBitmapButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, WindowAppliancePluginActivity.class);
            intent.putExtra(SampleBaseActivity.EXTRA_ROOM_UUID, getString(R.string.room_uuid));
            intent.putExtra(SampleBaseActivity.EXTRA_ROOM_TOKEN, getString(R.string.room_token));
            intent.putExtra(SampleBaseActivity.EXTRA_ALLOW_IMAGE_BITMAP_FALLBACK, true);
            startActivity(intent);
        });
        container.addView(imageBitmapButton, getLayoutParams());
    }

    private void addMode(LinearLayout container, String title, boolean multiViews, boolean appliance) {
        Button button = getButton(title);
        button.setOnClickListener(view -> startActivity(new Intent(this, WindowAppliancePluginActivity.class)
                .putExtra(WindowAppliancePluginActivity.EXTRA_MULTI_VIEWS, multiViews)
                .putExtra(WindowAppliancePluginActivity.EXTRA_APPLIANCE, appliance)
                .putExtra(SampleBaseActivity.EXTRA_NEW_DEMO_ROOM, true)));
        container.addView(button, getLayoutParams());
    }

    private LinearLayout.LayoutParams getLayoutParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(16, 16, 16, 16);
        return params;
    }

    private @NonNull Button getButton(String title) {
        Button button = new Button(this);
        button.setText(title);
        button.setTextSize(16);
        button.setAllCaps(false);
        return button;
    }
}

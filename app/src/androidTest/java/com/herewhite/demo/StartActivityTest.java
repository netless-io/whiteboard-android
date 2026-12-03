package com.herewhite.demo;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.Visibility.VISIBLE;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.content.Intent;

import androidx.test.rule.ActivityTestRule;

import org.junit.Rule;
import org.junit.Test;

public class StartActivityTest {
    @Rule
    public ActivityTestRule<StartActivity> activityRule =
            new ActivityTestRule<>(StartActivity.class, false, false);

    @Test
    public void showsFourModesAndBitmapEntry() {
        activityRule.launchActivity(new Intent());
        onView(withText("单白板 · 关闭 Appliance")).check(matches(isDisplayed()));
        onView(withText("单白板 · 开启 Appliance")).check(matches(isDisplayed()));
        onView(withText("多窗口 · 关闭 Appliance")).check(matches(isDisplayed()));
        onView(withText("多窗口 · 开启 Appliance")).check(matches(isDisplayed()));
        onView(withText(R.string.appliance_plugin_image_bitmap)).check(matches(isDisplayed()));
    }

    @Rule
    public ActivityTestRule<QaActivity> qaActivityRule =
            new ActivityTestRule<>(QaActivity.class, false, false);

    @Test
    public void qaPageRetainsItsDemoGroups() {
        qaActivityRule.launchActivity(new Intent());
        onView(withText(R.string.qa_single_window_group)).check(matches(withEffectiveVisibility(VISIBLE)));
        onView(withText(R.string.qa_window_group)).check(matches(withEffectiveVisibility(VISIBLE)));
        onView(withText(R.string.qa_resource_group)).check(matches(withEffectiveVisibility(VISIBLE)));
    }
}

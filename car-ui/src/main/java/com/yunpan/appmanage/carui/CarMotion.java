package com.yunpan.appmanage.carui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.os.Build;
import android.provider.Settings;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;

final class CarMotion {
    static final DecelerateInterpolator EASE_OUT = new DecelerateInterpolator(1.7f);
    private static final int LAUNCH_TAG = 0x7e43410c;
    private static final float DAMPING = .8f;
    private static final float FREQUENCY = 3.96f;
    private static final float DECAY = 5.28f;
    static final Interpolator LAUNCH_SPRING = input -> spring(input) / spring(1f);

    private CarMotion() {}

    static boolean enabled(Context context) {
        if (Build.VERSION.SDK_INT >= 26) return ValueAnimator.areAnimatorsEnabled();
        return Settings.Global.getFloat(context.getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f;
    }

    static void reset(View view) {
        view.animate().cancel();
        view.setAlpha(1f);
        view.setTranslationX(0f);
    }

    private static float spring(float progress) {
        double wave = Math.cos(FREQUENCY * progress)
                + DAMPING / .6f * Math.sin(FREQUENCY * progress);
        return (float) (1d - Math.exp(-DECAY * progress) * wave);
    }

    static void launch(View content) {
        if (!enabled(content.getContext())) return;
        finishLaunch(content);
        content.setTag(LAUNCH_TAG, Boolean.TRUE);
        content.setScaleX(.94f);
        content.setScaleY(.94f);
        content.setAlpha(.9f);
        content.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(420)
                .setInterpolator(LAUNCH_SPRING).withEndAction(() -> content.setTag(LAUNCH_TAG, null)).start();
    }

    static void finishLaunch(View content) {
        if (!Boolean.TRUE.equals(content.getTag(LAUNCH_TAG))) return;
        content.animate().cancel();
        content.setScaleX(1f);
        content.setScaleY(1f);
        content.setAlpha(1f);
        content.setTag(LAUNCH_TAG, null);
    }

    // Directional entry adapted from Lucian UX/UI Prompt #273 (MIT, Seokwoooo).
    // https://lucianlabs.dev/en/uxui-prompt/#273
    static void enter(View page, int direction) {
        reset(page);
        if (direction == 0 || !page.isShown() || !enabled(page.getContext())) return;
        page.setTranslationX(direction * CarUi.dp(page.getContext(), 16));
        page.setAlpha(.8f);
        page.animate().translationX(0).alpha(1).setDuration(200)
                .setInterpolator(EASE_OUT).start();
    }
}

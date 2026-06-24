package com.example.goodnote;

import android.annotation.SuppressLint;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

public class AnimationHelper {

    // Slide and fade in from bottom
    public static void slideInFromBottom(View view, long delay) {
        if (view == null) return;
        view.setTranslationY(120f);
        view.setAlpha(0f);
        view.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(600)
                .setStartDelay(delay)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    // Scale up and fade in (ideal for logos or buttons)
    public static void popIn(View view, long delay) {
        if (view == null) return;
        view.setScaleX(0.6f);
        view.setScaleY(0.6f);
        view.setAlpha(0f);
        view.animate()
                .scaleX(1.0f)
                .scaleY(1.0f)
                .alpha(1f)
                .setDuration(650)
                .setStartDelay(delay)
                .setInterpolator(new OvershootInterpolator(1.4f))
                .start();
    }

    // Add press effect (tactile feedback) to any view
    @SuppressLint("ClickableViewAccessibility")
    public static void addPressEffect(View view) {
        if (view == null) return;
        view.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(120).start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120).start();
                    break;
            }
            return false; // Return false so click listeners are still triggered
        });
    }
}

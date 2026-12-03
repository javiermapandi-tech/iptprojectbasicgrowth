package com.example.basicgrowth;

import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.text.InputType;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;

import androidx.core.content.ContextCompat;

/** Adds a show/hide (eye) icon to the end of a password EditText. */
public final class PasswordToggle {
    private static final int ICON_COLOR = 0xFFA2ADA4;

    private PasswordToggle() {}

    public static void attach(EditText et) {
        final boolean[] visible = {false};
        apply(et, visible[0]);

        et.setOnTouchListener((v, e) -> {
            int action = e.getAction();
            if (action != MotionEvent.ACTION_DOWN && action != MotionEvent.ACTION_UP) return false;
            if (!onIcon(et, e)) return false;
            if (action == MotionEvent.ACTION_UP) {
                visible[0] = !visible[0];
                apply(et, visible[0]);
            }
            return true; // swallow touches on the icon so it doesn't move the cursor
        });
    }

    private static boolean onIcon(EditText et, MotionEvent e) {
        Drawable d = et.getCompoundDrawablesRelative()[2];
        if (d == null) return false;
        int slop = Math.round(12 * et.getResources().getDisplayMetrics().density);
        int w = d.getIntrinsicWidth();
        boolean rtl = et.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        float x = e.getX();
        return rtl
                ? x <= et.getPaddingStart() + w + slop
                : x >= et.getWidth() - et.getPaddingEnd() - w - slop;
    }

    private static void apply(EditText et, boolean visible) {
        int sel = et.getSelectionEnd();
        et.setInputType(InputType.TYPE_CLASS_TEXT
                | (visible ? InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                : InputType.TYPE_TEXT_VARIATION_PASSWORD));
        et.setTypeface(Typeface.DEFAULT); // password mode resets the font
        if (sel >= 0) et.setSelection(sel);

        Drawable icon = ContextCompat.getDrawable(et.getContext(),
                visible ? R.drawable.ic_visibility_off : R.drawable.ic_visibility);
        if (icon != null) {
            icon = icon.mutate();
            icon.setTint(ICON_COLOR);
        }
        et.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, icon, null);
        et.setContentDescription(visible ? "Hide password" : "Show password");
    }
}

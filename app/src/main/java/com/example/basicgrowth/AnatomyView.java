package com.example.basicgrowth;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.Map;

/** Front and back body diagram; tap a muscle to pick it (same shapes as the web app). */
public class AnatomyView extends View {

    public interface OnMuscle {
        void onMuscle(String id);
    }

    private static final float W = 420f, H = 400f;
    private static final int SIL = 0xFF22302A;
    private static final int MUSCLE = 0xCC2F6B43;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF oval = new RectF();
    private String selected;
    private OnMuscle listener;

    public AnatomyView(Context c) {
        this(c, null);
    }

    public AnatomyView(Context c, AttributeSet a) {
        super(c, a);
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setColor(SIL);
        label.setColor(Ui.MUTED);
        label.setTextSize(12f);
        label.setTextAlign(Paint.Align.CENTER);
    }

    public void setOnMuscleListener(OnMuscle l) {
        listener = l;
    }

    public void setSelectedMuscle(String id) {
        selected = id;
        invalidate();
    }

    @Override
    protected void onMeasure(int wSpec, int hSpec) {
        int w = MeasureSpec.getSize(wSpec);
        setMeasuredDimension(w, Math.round(w * H / W));
    }

    @Override
    protected void onDraw(Canvas c) {
        float sc = getWidth() / W;
        c.save();
        c.scale(sc, sc);
        figure(c, 5);
        figure(c, 215);
        muscles(c, Data.FRONT, 5);
        muscles(c, Data.BACK, 215);
        c.drawText("Front", 105, 394, label);
        c.drawText("Back", 315, 394, label);
        c.restore();
    }

    private void figure(Canvas c, float ox) {
        fill.setStyle(Paint.Style.FILL);
        fill.setColor(SIL);
        c.drawCircle(100 + ox, 40, 18, fill);
        c.drawRect(92 + ox, 56, 108 + ox, 72, fill);
        path.reset();
        path.moveTo(58 + ox, 78);
        path.quadTo(100 + ox, 66, 142 + ox, 78);
        path.lineTo(130 + ox, 205);
        path.quadTo(100 + ox, 215, 70 + ox, 205);
        path.close();
        c.drawPath(path, fill);
        line.setStrokeWidth(20);
        c.drawLine(54 + ox, 88, 42 + ox, 190, line);
        c.drawLine(146 + ox, 88, 158 + ox, 190, line);
        line.setStrokeWidth(34);
        c.drawLine(86 + ox, 215, 82 + ox, 372, line);
        c.drawLine(114 + ox, 215, 118 + ox, 372, line);
    }

    private void muscles(Canvas c, Map<String, float[][]> set, float ox) {
        fill.setStyle(Paint.Style.FILL);
        for (Map.Entry<String, float[][]> e : set.entrySet()) {
            fill.setColor(e.getKey().equals(selected) ? Ui.ACCENT : MUSCLE);
            for (float[] s : e.getValue()) {
                float cx = s[0] + ox, cy = s[1];
                oval.set(cx - s[2], cy - s[3], cx + s[2], cy + s[3]);
                c.save();
                c.rotate(s[4], cx, cy);
                c.drawOval(oval, fill);
                c.restore();
            }
        }
    }

    private String hit(float x, float y) {
        String r = hitSet(Data.FRONT, 5, x, y);
        return r != null ? r : hitSet(Data.BACK, 215, x, y);
    }

    private String hitSet(Map<String, float[][]> set, float ox, float x, float y) {
        String best = null;
        float bestD = Float.MAX_VALUE;
        for (Map.Entry<String, float[][]> e : set.entrySet()) {
            for (float[] s : e.getValue()) {
                double rot = Math.toRadians(-s[4]);
                float dx = x - (s[0] + ox), dy = y - s[1];
                double lx = dx * Math.cos(rot) - dy * Math.sin(rot);
                double ly = dx * Math.sin(rot) + dy * Math.cos(rot);
                float rx = s[2] + 5, ry = s[3] + 5; // a little extra room for fingers
                float d = (float) ((lx / rx) * (lx / rx) + (ly / ry) * (ly / ry));
                if (d <= 1f && d < bestD) {
                    bestD = d;
                    best = e.getKey();
                }
            }
        }
        return best;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_DOWN) return true;
        if (e.getAction() == MotionEvent.ACTION_UP) {
            float sc = getWidth() / W;
            String id = hit(e.getX() / sc, e.getY() / sc);
            if (id != null) {
                selected = id;
                invalidate();
                performClick();
                if (listener != null) listener.onMuscle(id);
            }
            return true;
        }
        return super.onTouchEvent(e);
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}

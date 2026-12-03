package com.example.basicgrowth;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/** Month calendar (or a one-week strip) showing planned / completed workouts. */
public class CalendarWidget extends LinearLayout {

    public interface OnDay {
        void onDay(String key);
    }

    private final boolean weekMode;
    private final Calendar anchor = Calendar.getInstance();
    private final TextView title;
    private final Grid grid;
    private String selected = Data.todayKey();
    private OnDay listener;

    public CalendarWidget(Context c, boolean weekMode) {
        super(c);
        this.weekMode = weekMode;
        setOrientation(VERTICAL);
        resetAnchor();

        LinearLayout head = Ui.hbox(c);
        title = Ui.text(c, "", 16, Ui.TEXT, true);
        head.addView(title, Ui.weight(c, 1f));
        TextView prev = Ui.chip(c, "\u2039");
        prev.setOnClickListener(v -> go(-1));
        head.addView(prev);
        if (!weekMode) {
            TextView today = Ui.chip(c, "Today");
            today.setOnClickListener(v -> {
                resetAnchor();
                selected = Data.todayKey();
                refresh();
                if (listener != null) listener.onDay(null); // null = just moved, nothing to open
            });
            head.addView(today, Ui.lp(c, Ui.WRAP, Ui.WRAP, 6, 0, 0, 0));
        }
        TextView next = Ui.chip(c, "\u203A");
        next.setOnClickListener(v -> go(1));
        head.addView(next, Ui.lp(c, Ui.WRAP, Ui.WRAP, 6, 0, 0, 0));
        addView(head, new LayoutParams(Ui.MATCH, Ui.WRAP));

        grid = new Grid(c);
        addView(grid, Ui.lp(c, Ui.MATCH, Ui.WRAP, 0, 10, 0, 0));
        refresh();
    }

    public void setOnDayClick(OnDay l) {
        listener = l;
    }

    public String getSelected() {
        return selected;
    }

    private void resetAnchor() {
        anchor.setTimeInMillis(System.currentTimeMillis());
        if (weekMode) {
            anchor.add(Calendar.DAY_OF_MONTH, -(anchor.get(Calendar.DAY_OF_WEEK) - 1));
        } else {
            anchor.set(Calendar.DAY_OF_MONTH, 1);
        }
    }

    private void go(int n) {
        if (weekMode) anchor.add(Calendar.DAY_OF_MONTH, 7 * n);
        else anchor.add(Calendar.MONTH, n);
        refresh();
    }

    /** Re-read the schedule and redraw. */
    public void refresh() {
        Calendar mid = (Calendar) anchor.clone();
        if (weekMode) mid.add(Calendar.DAY_OF_MONTH, 3);
        title.setText(new SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(mid.getTime()));
        grid.requestLayout();
        grid.invalidate();
    }

    private class Grid extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        private final String[] dow = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        private final float density = getResources().getDisplayMetrics().density;
        private final float dowH = 24 * density;
        private final float cellH = (weekMode ? 52 : 62) * density;
        private final float gap = 2 * density;

        Grid(Context c) {
            super(c);
            p.setTextAlign(Paint.Align.CENTER);
        }

        private Calendar start() {
            Calendar s = (Calendar) anchor.clone();
            if (!weekMode) s.add(Calendar.DAY_OF_MONTH, -(s.get(Calendar.DAY_OF_WEEK) - 1));
            return s;
        }

        private int rows() {
            if (weekMode) return 1;
            Calendar c35 = start();
            c35.add(Calendar.DAY_OF_MONTH, 35);
            return c35.get(Calendar.MONTH) == anchor.get(Calendar.MONTH) ? 6 : 5;
        }

        @Override
        protected void onMeasure(int wSpec, int hSpec) {
            setMeasuredDimension(MeasureSpec.getSize(wSpec), Math.round(dowH + rows() * cellH));
        }

        @Override
        protected void onDraw(Canvas c) {
            float cw = getWidth() / 7f;
            p.setStyle(Paint.Style.FILL);
            p.setColor(Ui.MUTED);
            p.setTextSize(11 * density);
            for (int i = 0; i < 7; i++) c.drawText(dow[i], cw * i + cw / 2, dowH * 0.7f, p);

            ScheduleRepo repo = ScheduleRepo.get();
            String today = Data.todayKey();
            Calendar d = start();
            int n = rows() * 7;
            for (int i = 0; i < n; i++) {
                int col = i % 7, row = i / 7;
                r.set(cw * col + gap, dowH + cellH * row + gap, cw * (col + 1) - gap, dowH + cellH * (row + 1) - gap);
                String k = Data.key(d);
                boolean out = !weekMode && d.get(Calendar.MONTH) != anchor.get(Calendar.MONTH);
                int alpha = out ? 90 : 255;

                p.setStyle(Paint.Style.FILL);
                p.setColor(k.equals(selected) ? Ui.SEL : Ui.CARD);
                p.setAlpha(alpha);
                c.drawRoundRect(r, 8 * density, 8 * density, p);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth((k.equals(today) ? 1.8f : 1f) * density);
                p.setColor(k.equals(today) ? Ui.ACCENT : Ui.STROKE);
                p.setAlpha(alpha);
                c.drawRoundRect(r, 8 * density, 8 * density, p);

                p.setStyle(Paint.Style.FILL);
                p.setColor(Ui.TEXT);
                p.setAlpha(alpha);
                p.setTextSize(13 * density);
                float cx = r.centerX();
                c.drawText(String.valueOf(d.get(Calendar.DAY_OF_MONTH)), cx, r.top + 19 * density, p);

                ScheduleRepo.Day s = repo.day(k);
                if (s != null && !out) {
                    if (s.rest) {
                        p.setColor(Ui.MUTED);
                        p.setTextSize(9 * density);
                        c.drawText("Rest", cx, r.bottom - 8 * density, p);
                    } else if (!s.items.isEmpty()) {
                        int shown = Math.min(6, s.items.size());
                        float dotY = weekMode ? r.bottom - 10 * density : r.top + 32 * density;
                        float step = 7 * density;
                        float x0 = cx - step * (shown - 1) / 2f;
                        for (int j = 0; j < shown; j++) {
                            boolean done = s.items.get(j).done;
                            p.setStyle(done ? Paint.Style.FILL : Paint.Style.STROKE);
                            p.setStrokeWidth(1.2f * density);
                            p.setColor(done ? Ui.ACCENT : Ui.MUTED);
                            c.drawCircle(x0 + step * j, dotY, 2.2f * density, p);
                        }
                        if (!weekMode) {
                            int done = 0;
                            for (ScheduleRepo.Item it : s.items) if (it.done) done++;
                            p.setStyle(Paint.Style.FILL);
                            p.setColor(Ui.MUTED);
                            p.setTextSize(9 * density);
                            c.drawText(done + "/" + s.items.size() + " done", cx, r.bottom - 8 * density, p);
                        }
                    }
                }
                d.add(Calendar.DAY_OF_MONTH, 1);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (e.getAction() == MotionEvent.ACTION_DOWN) return true;
            if (e.getAction() == MotionEvent.ACTION_UP) {
                float y = e.getY() - dowH;
                if (y >= 0) {
                    int col = (int) (e.getX() / (getWidth() / 7f));
                    int row = (int) (y / cellH);
                    if (col >= 0 && col < 7 && row >= 0 && row < rows()) {
                        Calendar d = start();
                        d.add(Calendar.DAY_OF_MONTH, row * 7 + col);
                        selected = Data.key(d);
                        invalidate();
                        performClick();
                        if (listener != null) listener.onDay(selected);
                    }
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
}

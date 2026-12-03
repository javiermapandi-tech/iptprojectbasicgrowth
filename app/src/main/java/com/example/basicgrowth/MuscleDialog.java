package com.example.basicgrowth;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Calendar;

/** Exercises for one muscle: how-to steps, video link and "add to schedule". */
public class MuscleDialog {
    private final Context ctx;
    private final Data.Muscle muscle;
    private final ScheduleRepo repo = ScheduleRepo.get();
    private final LinearLayout body;
    private final Dialog dialog;
    private String date;
    private int index = 0;
    private String message = "";
    private Runnable onDismiss;

    public MuscleDialog(Context ctx, String muscleId, String date) {
        this.ctx = ctx;
        this.muscle = Data.MUSCLES.get(muscleId);
        this.date = date;
        body = new LinearLayout(ctx);
        dialog = Ui.shell(ctx, body);
        dialog.setOnDismissListener(d -> {
            if (onDismiss != null) onDismiss.run();
        });
        render();
    }

    public void setOnDismiss(Runnable r) {
        onDismiss = r;
    }

    public void show() {
        dialog.show();
    }

    private void render() {
        body.removeAllViews();
        Data.Exercise x = muscle.ex.get(index);

        LinearLayout head = Ui.hbox(ctx);
        head.addView(Ui.text(ctx, muscle.name, 22, Ui.TEXT, true), Ui.weight(ctx, 1f));
        TextView close = Ui.chip(ctx, "\u00D7");
        close.setOnClickListener(v -> dialog.dismiss());
        head.addView(close);
        body.addView(head);
        body.addView(Ui.text(ctx, "Choose an exercise to see how to do it.", 13, Ui.MUTED, false),
                Ui.lp(ctx, Ui.WRAP, Ui.WRAP, 0, 4, 0, 10));

        for (int i = 0; i < muscle.ex.size(); i++) {
            final int idx = i;
            Data.Exercise e = muscle.ex.get(i);
            TextView b = Ui.text(ctx, Ui.itemLabel(e.name, e.sets + " sets \u00D7 " + e.reps, false), 14, Ui.TEXT, false);
            b.setPadding(Ui.dp(ctx, 12), Ui.dp(ctx, 10), Ui.dp(ctx, 12), Ui.dp(ctx, 10));
            b.setBackground(Ui.box(ctx, i == index ? Ui.SEL : Ui.BG, i == index ? Ui.ACCENT : Ui.STROKE, 10));
            b.setOnClickListener(v -> {
                index = idx;
                message = "";
                render();
            });
            body.addView(b, Ui.lp(ctx, Ui.MATCH, Ui.WRAP, 0, 3, 0, 3));
        }

        body.addView(Ui.text(ctx, x.name, 18, Ui.TEXT, true), Ui.lp(ctx, Ui.WRAP, Ui.WRAP, 0, 16, 0, 6));
        TextView pill = Ui.text(ctx, x.sets + " sets \u00D7 " + x.reps, 12, Ui.ACCENT, true);
        pill.setPadding(Ui.dp(ctx, 10), Ui.dp(ctx, 4), Ui.dp(ctx, 10), Ui.dp(ctx, 4));
        pill.setBackground(Ui.box(ctx, Ui.SEL, 0, 20));
        body.addView(pill);

        for (int i = 0; i < x.steps.length; i++) {
            body.addView(Ui.text(ctx, (i + 1) + ". " + x.steps[i], 14, Ui.TEXT, false),
                    Ui.lp(ctx, Ui.WRAP, Ui.WRAP, 0, 8, 0, 0));
        }
        body.addView(Ui.text(ctx, "Key cue: " + x.cue, 13, Ui.MUTED, false), Ui.lp(ctx, Ui.WRAP, Ui.WRAP, 0, 10, 0, 0));

        TextView link = Ui.text(ctx, "Watch a video tutorial", 14, Ui.ACCENT, true);
        link.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.youtube.com/results?search_query=" + Uri.encode("how to " + x.name)));
            try {
                ctx.startActivity(i);
            } catch (ActivityNotFoundException ignored) {
            }
        });
        body.addView(link, Ui.lp(ctx, Ui.WRAP, Ui.WRAP, 0, 10, 0, 0));

        TextView day = Ui.picker(ctx, Data.nice(date));
        day.setOnClickListener(v -> {
            Calendar c = Data.parse(date);
            new DatePickerDialog(ctx, (view, y, m, d) -> {
                Calendar n = Calendar.getInstance();
                n.clear();
                n.set(y, m, d);
                date = Data.key(n);
                message = "";
                render();
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });
        body.addView(day, Ui.lp(ctx, Ui.MATCH, Ui.WRAP, 0, 14, 0, 0));

        Button add = Ui.button(ctx, "Add to schedule");
        add.setOnClickListener(v -> {
            message = repo.addExercise(date, muscle.id, index)
                    ? "Added to " + Data.nice(date) + "."
                    : "That day is a rest day. Turn it off in the calendar to add workouts.";
            render();
        });
        body.addView(add, Ui.lp(ctx, Ui.MATCH, Ui.WRAP, 0, 8, 0, 0));

        if (!message.isEmpty()) {
            TextView m = Ui.text(ctx, message, 13, Ui.MUTED, false);
            m.setGravity(Gravity.START);
            body.addView(m, Ui.lp(ctx, Ui.WRAP, Ui.WRAP, 0, 8, 0, 0));
        }
    }
}

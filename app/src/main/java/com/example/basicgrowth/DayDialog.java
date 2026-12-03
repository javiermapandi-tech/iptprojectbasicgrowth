package com.example.basicgrowth;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import java.util.List;

/** Plan one day: mark rest day, tick off / remove exercises, add new ones. */
public class DayDialog {
    private final Context ctx;
    private final String date;
    private final ScheduleRepo repo = ScheduleRepo.get();
    private final List<Data.Muscle> muscles = Data.muscleList();
    private final LinearLayout body;
    private final Dialog dialog;
    private int mu = 0;
    private int ei = 0;

    public DayDialog(Context ctx, String date) {
        this.ctx = ctx;
        this.date = date;
        body = new LinearLayout(ctx);
        dialog = Ui.shell(ctx, body);
        render();
    }

    public void setOnDismiss(Runnable r) {
        dialog.setOnDismissListener(d -> r.run());
    }

    public void show() {
        dialog.show();
    }

    private void render() {
        body.removeAllViews();
        ScheduleRepo.Day day = repo.dayOrEmpty(date);

        body.addView(Ui.text(ctx, Data.nice(date), 20, Ui.TEXT, true));

        CheckBox rest = new CheckBox(ctx);
        rest.setText("Make this a rest day");
        rest.setTextColor(Ui.TEXT);
        rest.setButtonTintList(ColorStateList.valueOf(Ui.ACCENT));
        rest.setChecked(day.rest);
        rest.setOnCheckedChangeListener((b, checked) -> {
            repo.setRest(date, checked);
            render();
        });
        body.addView(rest, Ui.lp(ctx, Ui.WRAP, Ui.WRAP, 0, 8, 0, 4));

        if (day.rest) {
            body.addView(Ui.text(ctx, "Rest day. Recovery is where the growth happens.", 14, Ui.MUTED, false));
        } else if (day.items.isEmpty()) {
            body.addView(Ui.text(ctx, "Nothing planned yet. Pick a muscle group and exercise below.", 14, Ui.MUTED, false));
        } else {
            for (int i = 0; i < day.items.size(); i++) {
                final int idx = i;
                ScheduleRepo.Item it = day.items.get(i);
                LinearLayout row = Ui.hbox(ctx);
                row.setPadding(Ui.dp(ctx, 10), Ui.dp(ctx, 6), Ui.dp(ctx, 6), Ui.dp(ctx, 6));
                row.setBackground(Ui.box(ctx, Ui.BG, Ui.STROKE, 10));

                CheckBox cb = new CheckBox(ctx);
                cb.setText(Ui.itemLabel(it.e, Ui.subtitle(it), it.done));
                cb.setTextColor(Ui.TEXT);
                cb.setTextSize(14);
                cb.setButtonTintList(ColorStateList.valueOf(Ui.ACCENT));
                cb.setChecked(it.done);
                cb.setOnCheckedChangeListener((b, checked) -> {
                    repo.toggleDone(date, idx);
                    render();
                });
                row.addView(cb, Ui.weight(ctx, 1f));

                TextView del = Ui.text(ctx, "\u00D7", 22, Ui.MUTED, false);
                del.setPadding(Ui.dp(ctx, 12), 0, Ui.dp(ctx, 12), 0);
                del.setOnClickListener(v -> {
                    repo.removeItem(date, idx);
                    render();
                });
                row.addView(del);
                body.addView(row, Ui.lp(ctx, Ui.MATCH, Ui.WRAP, 0, 4, 0, 4));
            }
        }

        if (!day.rest) {
            final TextView muscle = Ui.picker(ctx, muscles.get(mu).name);
            final TextView exercise = Ui.picker(ctx, exerciseLabel(muscles.get(mu).ex.get(ei)));
            muscle.setOnClickListener(v -> {
                String[] names = new String[muscles.size()];
                for (int i = 0; i < names.length; i++) names[i] = muscles.get(i).name;
                new AlertDialog.Builder(ctx).setTitle("Muscle group").setItems(names, (d, which) -> {
                    mu = which;
                    ei = 0;
                    render();
                }).show();
            });
            exercise.setOnClickListener(v -> {
                List<Data.Exercise> list = muscles.get(mu).ex;
                String[] names = new String[list.size()];
                for (int i = 0; i < names.length; i++) names[i] = exerciseLabel(list.get(i));
                new AlertDialog.Builder(ctx).setTitle("Exercise").setItems(names, (d, which) -> {
                    ei = which;
                    render();
                }).show();
            });
            body.addView(muscle, Ui.lp(ctx, Ui.MATCH, Ui.WRAP, 0, 14, 0, 0));
            body.addView(exercise, Ui.lp(ctx, Ui.MATCH, Ui.WRAP, 0, 8, 0, 0));

            android.widget.Button add = Ui.button(ctx, "Add to this day");
            add.setOnClickListener(v -> {
                repo.addExercise(date, muscles.get(mu).id, ei);
                render();
            });
            body.addView(add, Ui.lp(ctx, Ui.MATCH, Ui.WRAP, 0, 10, 0, 0));
        }

        TextView done = Ui.chip(ctx, "Done");
        done.setOnClickListener(v -> dialog.dismiss());
        LinearLayout.LayoutParams p = Ui.lp(ctx, Ui.WRAP, Ui.WRAP, 0, 14, 0, 0);
        p.gravity = Gravity.END;
        body.addView(done, p);
    }

    private static String exerciseLabel(Data.Exercise x) {
        return x.name + " (" + x.sets + "\u00D7" + x.reps + ")";
    }
}

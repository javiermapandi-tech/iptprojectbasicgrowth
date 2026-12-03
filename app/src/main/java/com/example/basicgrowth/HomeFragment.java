package com.example.basicgrowth;

import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class HomeFragment extends Fragment {
    private final ScheduleRepo repo = ScheduleRepo.get();
    private CalendarWidget cal;
    private LinearLayout todayBody;
    private TextView todayPill;

    private final ScheduleRepo.Listener listener = new ScheduleRepo.Listener() {
        @Override
        public void onChanged() {
            refresh();
        }

        @Override
        public void onError(String msg) {
            if (getContext() != null) Toast.makeText(getContext(), msg, Toast.LENGTH_LONG).show();
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        Context c = requireContext();
        ScrollView sv = Ui.scroll(c);
        LinearLayout col = Ui.column(sv);

        // Muscle groups
        LinearLayout muscleCard = Ui.card(c);
        muscleCard.addView(Ui.text(c, "Muscle Groups", 16, Ui.TEXT, true));
        muscleCard.addView(Ui.text(c, "Tap a muscle to see exercises", 12, Ui.MUTED, false));
        AnatomyView body = new AnatomyView(c);
        muscleCard.addView(body, Ui.lp(c, Ui.MATCH, Ui.WRAP, 0, 8, 0, 0));
        col.addView(muscleCard, Ui.lp(c, Ui.MATCH, Ui.WRAP, 0, 4, 0, 12));

        // Today's workout
        LinearLayout todayCard = Ui.card(c);
        LinearLayout th = Ui.hbox(c);
        th.addView(Ui.text(c, "Today\u2019s workout", 16, Ui.TEXT, true), Ui.weight(c, 1f));
        todayPill = Ui.text(c, "", 12, Ui.ACCENT, true);
        th.addView(todayPill);
        todayCard.addView(th);
        todayBody = Ui.vbox(c);
        todayCard.addView(todayBody, Ui.lp(c, Ui.MATCH, Ui.WRAP, 0, 6, 0, 0));
        col.addView(todayCard, Ui.lp(c, Ui.MATCH, Ui.WRAP, 0, 0, 0, 12));

        // Week strip
        LinearLayout calCard = Ui.card(c);
        LinearLayout ch = Ui.hbox(c);
        LinearLayout titles = Ui.vbox(c);
        titles.addView(Ui.text(c, "Workout Calendar", 16, Ui.TEXT, true));
        titles.addView(Ui.text(c, "Plan your week and track your progress", 12, Ui.MUTED, false));
        ch.addView(titles, Ui.weight(c, 1f));
        TextView view = Ui.chip(c, "View Calendar");
        view.setOnClickListener(v -> ((AppActivity) requireActivity()).showTab(1));
        ch.addView(view);
        calCard.addView(ch);
        cal = new CalendarWidget(c, true);
        calCard.addView(cal, Ui.lp(c, Ui.MATCH, Ui.WRAP, 0, 12, 0, 0));
        col.addView(calCard, Ui.lp(c, Ui.MATCH, Ui.WRAP, 0, 0, 0, 12));

        body.setOnMuscleListener(id -> {
            MuscleDialog d = new MuscleDialog(requireActivity(), id, cal.getSelected());
            d.setOnDismiss(() -> body.setSelectedMuscle(null));
            d.show();
        });
        cal.setOnDayClick(key -> {
            if (key == null) return;
            DayDialog d = new DayDialog(requireActivity(), key);
            d.show();
        });
        return sv;
    }

    @Override
    public void onStart() {
        super.onStart();
        repo.addListener(listener);
        refresh();
    }

    @Override
    public void onStop() {
        repo.removeListener(listener);
        super.onStop();
    }

    private void refresh() {
        if (getView() == null || todayBody == null) return;
        Context c = requireContext();
        cal.refresh();

        String k = Data.todayKey();
        ScheduleRepo.Day day = repo.dayOrEmpty(k);
        int done = 0;
        for (ScheduleRepo.Item it : day.items) if (it.done) done++;
        todayPill.setText(!day.rest && !day.items.isEmpty() ? done + "/" + day.items.size() + " done" : "");

        todayBody.removeAllViews();
        if (day.rest) {
            todayBody.addView(Ui.text(c, "Rest day today. Recover well.", 14, Ui.MUTED, false));
        } else if (day.items.isEmpty()) {
            todayBody.addView(Ui.text(c, "Nothing scheduled today. Tap a muscle above to add a workout.", 14, Ui.MUTED, false));
        } else {
            for (int i = 0; i < day.items.size(); i++) {
                final int idx = i;
                ScheduleRepo.Item it = day.items.get(i);
                CheckBox cb = new CheckBox(c);
                cb.setText(Ui.itemLabel(it.e, Ui.subtitle(it), it.done));
                cb.setTextColor(Ui.TEXT);
                cb.setTextSize(14);
                cb.setButtonTintList(ColorStateList.valueOf(Ui.ACCENT));
                cb.setChecked(it.done);
                cb.setOnCheckedChangeListener((b, checked) -> repo.toggleDone(k, idx));
                todayBody.addView(cb, Ui.lp(c, Ui.MATCH, Ui.WRAP, 0, 2, 0, 2));
            }
            if (done == day.items.size()) {
                todayBody.addView(Ui.text(c, "All done for today. Nice work! See it on your Profile.", 13, Ui.ACCENT, false),
                        Ui.lp(c, Ui.WRAP, Ui.WRAP, 0, 8, 0, 0));
            }
        }
    }
}

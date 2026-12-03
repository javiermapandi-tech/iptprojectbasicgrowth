package com.example.basicgrowth;

import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class CalendarFragment extends Fragment {
    private final ScheduleRepo repo = ScheduleRepo.get();
    private CalendarWidget cal;
    private final TextView[] statValues = new TextView[3];
    private TextView hint;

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

        LinearLayout card = Ui.card(c);
        cal = new CalendarWidget(c, false);
        card.addView(cal);
        hint = Ui.text(c, "", 12, Ui.MUTED, false);
        card.addView(hint, Ui.lp(c, Ui.WRAP, Ui.WRAP, 0, 10, 0, 0));
        col.addView(card, Ui.lp(c, Ui.MATCH, Ui.WRAP, 0, 4, 0, 12));

        LinearLayout stats = Ui.hbox(c);
        String[] labels = {"Workouts completed", "Active days", "Last 7 days"};
        for (int i = 0; i < 3; i++) {
            LinearLayout tile = Ui.vbox(c);
            tile.setGravity(Gravity.CENTER);
            int p = Ui.dp(c, 12);
            tile.setPadding(p, p, p, p);
            tile.setBackground(Ui.box(c, Ui.CARD, Ui.STROKE, 14));
            statValues[i] = Ui.text(c, "0", 26, Ui.ACCENT, true);
            TextView label = Ui.text(c, labels[i], 11, Ui.MUTED, false);
            label.setGravity(Gravity.CENTER);
            tile.addView(statValues[i]);
            tile.addView(label);
            stats.addView(tile, Ui.lp(c, 0, Ui.WRAP, i == 0 ? 0 : 4, 0, i == 2 ? 0 : 4, 0));
            ((LinearLayout.LayoutParams) tile.getLayoutParams()).weight = 1f;
        }
        col.addView(stats, Ui.lp(c, Ui.MATCH, Ui.WRAP, 0, 0, 0, 12));

        cal.setOnDayClick(key -> {
            updateHint();
            if (key == null) return; // "Today" button: only moves the calendar
            new DayDialog(requireActivity(), key).show();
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

    private void updateHint() {
        if (hint != null && cal != null) {
            hint.setText("Tap a day to plan it, add workouts or mark it as a rest day. Selected day: "
                    + Data.nice(cal.getSelected()));
        }
    }

    private void refresh() {
        if (getView() == null || cal == null) return;
        cal.refresh();
        updateHint();
        int[] s = repo.stats();
        for (int i = 0; i < 3; i++) statValues[i].setText(String.valueOf(s[i]));
    }
}

package com.example.basicgrowth;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class AboutFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        Context c = requireContext();
        ScrollView sv = Ui.scroll(c);
        LinearLayout col = Ui.column(sv);
        col.addView(Ui.text(c, "About Basic Growth", 20, Ui.TEXT, true), Ui.lp(c, Ui.WRAP, Ui.WRAP, 0, 12, 0, 12));
        String[] paras = {
                "Basic Growth helps you train with a plan. Build strength, grow better: that\u2019s the idea behind everything here.",
                "Start on the Home page. Tap a muscle on the body, see which exercises to do and how many sets and reps, then add them to your schedule.",
                "Use the Calendar to plan each week. Open any day to add workouts, remove them, or mark it as a rest day so you recover as well as you train."
        };
        for (String p : paras) {
            col.addView(Ui.text(c, p, 14, Ui.MUTED, false), Ui.lp(c, Ui.MATCH, Ui.WRAP, 0, 0, 0, 14));
        }
        return sv;
    }
}

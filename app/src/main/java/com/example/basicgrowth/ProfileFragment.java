package com.example.basicgrowth;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;

public class ProfileFragment extends Fragment {
    private final ScheduleRepo repo = ScheduleRepo.get();
    private LinearLayout list;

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

        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        String name = u != null && u.getDisplayName() != null && !u.getDisplayName().isEmpty() ? u.getDisplayName() : "User";
        String email = u != null && u.getEmail() != null ? u.getEmail() : "";
        col.addView(Ui.text(c, name, 24, Ui.TEXT, true), Ui.lp(c, Ui.WRAP, Ui.WRAP, 0, 12, 0, 0));
        col.addView(Ui.text(c, email, 14, Ui.MUTED, false), Ui.lp(c, Ui.WRAP, Ui.WRAP, 0, 2, 0, 16));
        col.addView(Ui.text(c, "Completed workouts", 15, Ui.TEXT, true), Ui.lp(c, Ui.WRAP, Ui.WRAP, 0, 0, 0, 6));

        list = Ui.vbox(c);
        col.addView(list, Ui.lp(c, Ui.MATCH, Ui.WRAP, 0, 0, 0, 20));

        Button logout = Ui.button(c, "Log out");
        logout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            repo.clear();
            Intent i = new Intent(requireActivity(), MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
        col.addView(logout, Ui.lp(c, Ui.MATCH, Ui.WRAP, 0, 0, 0, 8));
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
        if (getView() == null || list == null) return;
        Context c = requireContext();
        list.removeAllViews();
        List<ScheduleRepo.Row> rows = repo.completed();
        if (rows.isEmpty()) {
            String msg = repo.isReady()
                    ? "Nothing completed yet. Tick a workout on its day in the calendar once you finish it."
                    : "Loading\u2026";
            list.addView(Ui.text(c, msg, 14, Ui.MUTED, false));
            return;
        }
        for (int i = 0; i < rows.size(); i++) {
            ScheduleRepo.Row r = rows.get(i);
            if (i == 0 || !rows.get(i - 1).date.equals(r.date)) {
                list.addView(Ui.text(c, Data.nice(r.date), 13, Ui.MUTED, true), Ui.lp(c, Ui.WRAP, Ui.WRAP, 0, 14, 0, 6));
            }
            LinearLayout item = Ui.vbox(c);
            item.setPadding(0, Ui.dp(c, 6), 0, Ui.dp(c, 8));
            TextView name = Ui.text(c, r.item.e, 14, Ui.TEXT, true);
            TextView sub = Ui.text(c, Ui.subtitle(r.item), 12, Ui.ACCENT, false);
            item.addView(name);
            item.addView(sub);
            list.addView(item);
            list.addView(Ui.divider(c));
        }
    }
}

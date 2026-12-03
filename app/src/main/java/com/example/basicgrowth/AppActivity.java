package com.example.basicgrowth;

import android.content.Intent;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;

/** Main screen after login: Home / Calendar / About / Profile with a bottom bar. */
public class AppActivity extends AppCompatActivity {
    private static final int[] NAV = {R.id.navHome, R.id.navCalendar, R.id.navAbout, R.id.navProfile};
    private int tab = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            goToLogin();
            return;
        }
        setContentView(R.layout.activity_app);

        View root = findViewById(R.id.appRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets b = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(b.left, b.top, b.right, b.bottom);
            return insets;
        });

        SpannableString title = new SpannableString("Basic Growth");
        title.setSpan(new ForegroundColorSpan(Ui.TEXT), 0, 5, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        title.setSpan(new ForegroundColorSpan(Ui.ACCENT), 6, title.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        ((TextView) findViewById(R.id.headerTitle)).setText(title);

        for (int i = 0; i < NAV.length; i++) {
            final int index = i;
            findViewById(NAV[i]).setOnClickListener(v -> showTab(index));
        }

        ScheduleRepo.get().start();

        if (savedInstanceState == null) {
            showTab(0);
        } else {
            tab = savedInstanceState.getInt("tab", 0);
            highlight(tab);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("tab", tab);
    }

    public void showTab(int index) {
        tab = index;
        Fragment f;
        switch (index) {
            case 1:
                f = new CalendarFragment();
                break;
            case 2:
                f = new AboutFragment();
                break;
            case 3:
                f = new ProfileFragment();
                break;
            default:
                f = new HomeFragment();
        }
        getSupportFragmentManager().beginTransaction().replace(R.id.container, f).commit();
        highlight(index);
    }

    private void highlight(int index) {
        for (int i = 0; i < NAV.length; i++) {
            ViewGroup item = findViewById(NAV[i]);
            ImageView icon = (ImageView) item.getChildAt(0);
            TextView label = (TextView) item.getChildAt(1);
            int color = i == index ? Ui.ACCENT : Ui.MUTED;
            icon.setColorFilter(color);
            label.setTextColor(color);
            label.setTypeface(null, i == index ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        }
    }

    private void goToLogin() {
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}

package com.taskflow.android.ui.onboarding;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.button.MaterialButton;
import com.taskflow.android.R;
import com.taskflow.android.data.local.SessionManager;
import com.taskflow.android.ui.auth.LoginActivity;

import java.util.ArrayList;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private LinearLayout dotsLayout;
    private MaterialButton btnNext;
    private MaterialButton btnSkip;
    private OnboardingAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        viewPager = findViewById(R.id.viewPager);
        dotsLayout = findViewById(R.id.dotsLayout);
        btnNext = findViewById(R.id.btnNext);
        btnSkip = findViewById(R.id.btnSkip);

        setupOnboardingItems();
        setupDots(0);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                setupDots(position);
                if (position == adapter.getItemCount() - 1) {
                    btnNext.setText(R.string.get_started);
                } else {
                    btnNext.setText(R.string.next);
                }
            }
        });

        btnNext.setOnClickListener(v -> {
            int current = viewPager.getCurrentItem();
            if (current < adapter.getItemCount() - 1) {
                viewPager.setCurrentItem(current + 1);
            } else {
                finishOnboarding();
            }
        });

        btnSkip.setOnClickListener(v -> finishOnboarding());
    }

    private void setupOnboardingItems() {
        List<OnboardingItem> items = new ArrayList<>();
        items.add(new OnboardingItem(
                R.drawable.ic_onboarding_tasks,
                "Organize Your Tasks",
                "Create, categorize, and manage your tasks with ease. Stay on top of everything."
        ));
        items.add(new OnboardingItem(
                R.drawable.ic_onboarding_reminders,
                "Set Reminders",
                "Never miss a deadline. Set reminders and get notified at the right time."
        ));
        items.add(new OnboardingItem(
                R.drawable.ic_onboarding_productivity,
                "Stay Productive",
                "Track your progress with statistics and insights. Build better habits."
        ));

        adapter = new OnboardingAdapter(items);
        viewPager.setAdapter(adapter);
    }

    private void setupDots(int currentPage) {
        dotsLayout.removeAllViews();
        int dotCount = adapter.getItemCount();
        ImageView[] dots = new ImageView[dotCount];

        for (int i = 0; i < dotCount; i++) {
            dots[i] = new ImageView(this);
            int drawable = (i == currentPage) ?
                    R.drawable.bg_dot_active : R.drawable.bg_dot_inactive;
            dots[i].setImageDrawable(ContextCompat.getDrawable(this, drawable));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(8, 0, 8, 0);
            dotsLayout.addView(dots[i], params);
        }
    }

    private void finishOnboarding() {
        SessionManager sessionManager = new SessionManager(this);
        sessionManager.setOnboardingCompleted(true);
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}

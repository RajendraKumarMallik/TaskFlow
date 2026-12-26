package com.taskflow.android.ui.calendar;

import android.graphics.Color;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.taskflow.android.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Grid adapter for the calendar view. Shows day numbers for the displayed month.
 * Days outside the current month are dimmed. Today is highlighted.
 */
public class CalendarGridAdapter extends RecyclerView.Adapter<CalendarGridAdapter.DayViewHolder> {

    private final List<Date> days = new ArrayList<>();
    private final Calendar displayedMonth;
    private final OnDateClickListener listener;
    private final Calendar today = Calendar.getInstance();
    private int selectedPosition = -1;

    private final SimpleDateFormat dayOfMonthFmt = new SimpleDateFormat("d", Locale.getDefault());

    public interface OnDateClickListener {
        void onDateClick(Date date);
    }

    public CalendarGridAdapter(Calendar displayedMonth, OnDateClickListener listener) {
        this.displayedMonth = (Calendar) displayedMonth.clone();
        this.listener = listener;
        computeDays();
    }

    private void computeDays() {
        days.clear();
        Calendar cal = (Calendar) displayedMonth.clone();
        cal.set(Calendar.DAY_OF_MONTH, 1);

        // Fill leading blanks for days before the 1st
        int firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY;
        cal.add(Calendar.DAY_OF_MONTH, -firstDayOfWeek);

        // Always show 6 weeks × 7 days = 42 cells
        for (int i = 0; i < 42; i++) {
            days.add(cal.getTime());
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    @NonNull
    @Override
    public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_calendar_day, parent, false);
        return new DayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DayViewHolder holder, int position) {
        Date date = days.get(position);
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);

        boolean isCurrentMonth = cal.get(Calendar.MONTH) == displayedMonth.get(Calendar.MONTH);
        boolean isToday = cal.get(Calendar.YEAR) == today.get(Calendar.YEAR)
                && cal.get(Calendar.MONTH) == today.get(Calendar.MONTH)
                && cal.get(Calendar.DAY_OF_MONTH) == today.get(Calendar.DAY_OF_MONTH);

        holder.tvDay.setText(dayOfMonthFmt.format(date));

        if (!isCurrentMonth) {
            holder.tvDay.setAlpha(0.3f);
        } else {
            holder.tvDay.setAlpha(1.0f);
        }

        if (isToday) {
            holder.tvDay.setTypeface(null, Typeface.BOLD);
            holder.tvDay.setBackgroundResource(R.drawable.bg_circle);
        } else {
            holder.tvDay.setTypeface(null, Typeface.NORMAL);
            holder.tvDay.setBackground(null);
        }

        if (position == selectedPosition) {
            holder.tvDay.setBackgroundResource(R.drawable.bg_status_chip);
        }

        holder.itemView.setOnClickListener(v -> {
            int prev = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            if (prev >= 0) notifyItemChanged(prev);
            notifyItemChanged(selectedPosition);
            listener.onDateClick(date);
        });
    }

    @Override
    public int getItemCount() {
        return days.size();
    }

    static class DayViewHolder extends RecyclerView.ViewHolder {
        final TextView tvDay;

        DayViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDay = itemView.findViewById(R.id.tvDay);
        }
    }
}

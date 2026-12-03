package com.spark.sportsacademy.Adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.spark.sportsacademy.R;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Map;

public class TrainerCalendarAdapter extends RecyclerView.Adapter<TrainerCalendarAdapter.CalendarViewHolder> {
    private Context context;
    private ArrayList<String> calendarDays;
    private int currentYear;
    private int currentMonth;
    private Map<String, String> attendanceStatus;
    private Map<String, Integer> matchCounts;
    private Map<String, Integer> sessionCounts;
    private OnDateClickListener listener;

    public interface OnDateClickListener {
        void onDateClick(int day);
    }

    public TrainerCalendarAdapter(Context context, ArrayList<String> calendarDays, 
                                  Map<String, String> attendanceStatus, 
                                  Map<String, Integer> matchCounts, 
                                  Map<String, Integer> sessionCounts, 
                                  int year, int month, 
                                  OnDateClickListener listener) {
        this.context = context;
        this.calendarDays = calendarDays;
        this.attendanceStatus = attendanceStatus;
        this.matchCounts = matchCounts;
        this.sessionCounts = sessionCounts;
        this.currentYear = year;
        this.currentMonth = month;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CalendarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_calendar_day, parent, false);
        return new CalendarViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CalendarViewHolder holder, int position) {
        String day = calendarDays.get(position);

        if (day.isEmpty()) {
            holder.tvDate.setText("");
            holder.tvDate.setBackgroundColor(Color.TRANSPARENT);
            holder.itemView.setClickable(false);
            holder.tvEventCount.setVisibility(View.GONE);
            holder.tvSessionCount.setVisibility(View.GONE);
        } else {
            holder.tvDate.setText(day);
            int dayInt = Integer.parseInt(day);
            String status = attendanceStatus.get(day);

            // Match Counts (Red Badge) - Extra Duties
            if (matchCounts != null && matchCounts.containsKey(day)) {
                int count = matchCounts.get(day);
                if (count > 0) {
                    holder.tvEventCount.setText(String.valueOf(count));
                    holder.tvEventCount.setVisibility(View.VISIBLE);
                } else {
                    holder.tvEventCount.setVisibility(View.GONE);
                }
            } else {
                holder.tvEventCount.setVisibility(View.GONE);
            }

            // Session Counts (Blue Badge) - Morning/Evening/Night
            if (sessionCounts != null && sessionCounts.containsKey(day)) {
                int count = sessionCounts.get(day);
                if (count > 0) {
                    holder.tvSessionCount.setText(String.valueOf(count));
                    holder.tvSessionCount.setVisibility(View.VISIBLE);
                } else {
                    holder.tvSessionCount.setVisibility(View.GONE);
                }
            } else {
                holder.tvSessionCount.setVisibility(View.GONE);
            }

            Calendar calendar = Calendar.getInstance();
            calendar.set(currentYear, currentMonth, dayInt);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);

            holder.itemView.setClickable(true);
            holder.itemView.setFocusable(true);
            holder.itemView.setBackgroundResource(R.drawable.bg_calendar_day); // Default bg
            
            // Add ripple effect
            android.util.TypedValue outValue = new android.util.TypedValue();
            context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true);
            holder.itemView.setForeground(context.getDrawable(outValue.resourceId));

            holder.tvDate.setBackgroundColor(Color.TRANSPARENT);
            holder.tvDate.setTextColor(Color.BLACK);

            Calendar today = Calendar.getInstance();
            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);

            if (calendar.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
                holder.tvDate.setBackgroundResource(R.drawable.bg_calendar_day_weekoff);
                holder.tvDate.setTextColor(Color.GRAY);
            } else if (calendar.after(today)) {
                holder.tvDate.setTextColor(Color.LTGRAY);
            } else {
                if (status != null) {
                    applyStatusStyles(holder, status);
                } else {
                    // Default for past days with no record
                    holder.tvDate.setBackgroundResource(R.drawable.bg_calendar_day_absent);
                    holder.tvDate.setTextColor(Color.WHITE);
                }
            }

            holder.itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDateClick(dayInt);
                }
            });
        }
    }

    private void applyStatusStyles(CalendarViewHolder holder, String status) {
        if (status.equals("Full") || status.equals("Present")) {
            holder.tvDate.setBackgroundResource(R.drawable.bg_calendar_day_present);
            holder.tvDate.setTextColor(Color.WHITE);
        } else if (status.equals("Holiday")) {
            holder.tvDate.setBackgroundResource(R.drawable.bg_calendar_day_holiday);
            holder.tvDate.setTextColor(Color.WHITE);
        } else if (status.equals("No Status") || status.equals("Absent")) {
            holder.tvDate.setBackgroundResource(R.drawable.bg_calendar_day_absent);
            holder.tvDate.setTextColor(Color.WHITE);
        }
    }

    @Override
    public int getItemCount() {
        return calendarDays.size();
    }

    public static class CalendarViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate;
        TextView tvEventCount;
        TextView tvSessionCount;

        public CalendarViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvEventCount = itemView.findViewById(R.id.tvEventCount);
            tvSessionCount = itemView.findViewById(R.id.tvSessionCount);
        }
    }
}

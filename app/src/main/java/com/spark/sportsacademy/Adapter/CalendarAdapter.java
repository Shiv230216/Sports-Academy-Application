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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CalendarAdapter extends RecyclerView.Adapter<CalendarAdapter.CalendarViewHolder> {
    private Context context;
    private ArrayList<String> calendarDays;
    private int currentYear;
    private int currentMonth;
    private int currentDay;
    private Map<String, String> attendanceStatus;
    private Map<String, Integer> matchCounts;
    private Map<String, Integer> sessionCounts;
    private boolean noData; // Flag to indicate if there is no data
    private List<String> weekOffDays; 

    public CalendarAdapter(Context context, ArrayList<String> calendarDays, Map<String, String> attendanceStatus, Map<String, Integer> matchCounts, Map<String, Integer> sessionCounts, boolean noData, int year, int month, List<String> weekOffDays) {
        this.context = context;
        this.calendarDays = calendarDays;
        this.attendanceStatus = attendanceStatus;
        this.matchCounts = matchCounts;
        this.sessionCounts = sessionCounts;
        this.noData = noData; 
        this.weekOffDays = weekOffDays; 

        this.currentYear = year;
        this.currentMonth = month;

        Calendar calendar = Calendar.getInstance();
        currentDay = calendar.get(Calendar.DAY_OF_MONTH);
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
        } else {
            holder.tvDate.setText(day);
            String status = attendanceStatus.get(day); 
            
            // Match Counts (Red Badge)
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

            // Session Counts (Blue Badge)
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
            calendar.set(currentYear, currentMonth, Integer.parseInt(day));
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);

            Calendar today = Calendar.getInstance();
            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);

            String weekday = new SimpleDateFormat("EEEE", Locale.ENGLISH).format(calendar.getTime());
            
            holder.tvDate.setBackgroundColor(Color.TRANSPARENT);
            holder.tvDate.setTextColor(Color.BLACK);

            if (weekOffDays != null && weekOffDays.contains(weekday)) {
                holder.tvDate.setBackgroundResource(R.drawable.bg_calendar_day_weekoff); 
                holder.tvDate.setTextColor(Color.GRAY);
                holder.itemView.setClickable(false); 
            } else if (calendar.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
                holder.tvDate.setBackgroundResource(R.drawable.bg_calendar_day_weekoff); 
                holder.tvDate.setTextColor(Color.GRAY);
                holder.itemView.setClickable(false); 
            } else if (calendar.after(today)) {
                holder.tvDate.setTextColor(Color.LTGRAY);
                holder.tvDate.setBackgroundColor(Color.TRANSPARENT);
                holder.itemView.setClickable(false);
            } else if (calendar.equals(today)) {
                if (status != null) {
                    applyStatusStyles(holder, status);
                } else {
                    holder.tvDate.setTextColor(Color.BLACK);
                    holder.tvDate.setBackgroundColor(Color.TRANSPARENT);
                }
                holder.itemView.setClickable(true);
            } else {
                if (noData) {
                    holder.tvDate.setBackgroundColor(Color.TRANSPARENT);
                    holder.itemView.setClickable(false);
                } else {
                    if (status != null) {
                        applyStatusStyles(holder, status);
                    } else {
                        holder.tvDate.setBackgroundResource(R.drawable.bg_calendar_day_absent);
                        holder.tvDate.setTextColor(Color.WHITE);
                    }
                    holder.itemView.setClickable(true);
                }
            }
        }
    }

    private void applyStatusStyles(CalendarViewHolder holder, String status) {
        if (status.equals("Full")) {
            holder.tvDate.setBackgroundResource(R.drawable.bg_calendar_day_present); 
            holder.tvDate.setTextColor(Color.WHITE);
        } else if (status.equals("Half")) {
            holder.tvDate.setBackgroundResource(R.drawable.bg_calendar_day_half); 
            holder.tvDate.setTextColor(Color.BLACK);
        } else if (status.equals("No Status")) {
            holder.tvDate.setBackgroundResource(R.drawable.bg_calendar_day_absent); 
            holder.tvDate.setTextColor(Color.WHITE);
        } else if (status.equals("Holiday")) {
            holder.tvDate.setBackgroundResource(R.drawable.bg_calendar_day_holiday); 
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

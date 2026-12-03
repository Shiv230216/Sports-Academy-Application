package com.spark.sportsacademy.Coach.Adapter;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.spark.sportsacademy.Coach.Model.Student;
import com.spark.sportsacademy.Coach.PlayerssActivity;
import com.spark.sportsacademy.R;

import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.ViewHolder> {

    private final List<Student> studentList;
    private final Context context;
    private final SharedPreferences prefs;

    public StudentAdapter(Context context, List<Student> studentList) {
        this.context = context;
        this.studentList = studentList;
        this.prefs = context.getSharedPreferences("academy_session", Context.MODE_PRIVATE);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_student_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Student student = studentList.get(position);
        if (student == null) return;

        // Log debug info
        Log.d("StudentAdapter", "Binding student: " + student.toString());

        // Display student name
        holder.txtName.setText(student.getName() != null ? student.getName() : "N/A");

        // Details: show phone, sport, and session
        holder.txtDetails.setText(
                "Phone: " + (student.getPhone() != null ? student.getPhone() : "N/A") +
                        " • Sport: " + (student.getSport() != null ? student.getSport() : "N/A") +
                        " • Session: " + (student.getSession() != null ? student.getSession() : "N/A")
        );

        if (student.isActive()) {
            holder.cardView.setAlpha(1.0f);
            holder.txtAttendance.setText("View Details");
            holder.txtAttendance.setTextColor(android.graphics.Color.parseColor("#4A5568"));
        } else {
            holder.cardView.setAlpha(0.6f);
            holder.txtAttendance.setText("Inactive");
            holder.txtAttendance.setTextColor(android.graphics.Color.RED);
        }

        // WhatsApp redirection
        holder.imgCall.setOnClickListener(v -> {
            String phone = student.getPhone();
            if (phone != null && !phone.isEmpty()) {
                try {
                    String url = "https://wa.me/" + (phone.startsWith("+") ? phone.substring(1) : (phone.startsWith("91") ? phone : "91" + phone));
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setData(android.net.Uri.parse(url));
                    context.startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(context, "WhatsApp not installed", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(context, "Phone number not available", Toast.LENGTH_SHORT).show();
            }
        });

        // On card click → open PlayerssActivity
        holder.cardView.setOnClickListener(v -> {
            String playerPhone = student.getPhone();

            if (playerPhone == null || playerPhone.trim().isEmpty()) {
                Toast.makeText(context, "Player phone missing!", Toast.LENGTH_SHORT).show();
                Log.e("StudentAdapter", "NULL phone for: " + student.getName());
                return;
            }

            playerPhone = playerPhone.trim();

            // Save player ID (phone) for later use
            prefs.edit().putString("playerId", playerPhone).apply();

            Log.d("StudentAdapter", "Opening player: " + student.getName() + " | Phone: " + playerPhone);

            Intent intent = new Intent(context, PlayerssActivity.class);
            intent.putExtra("playerPhone", playerPhone);
            intent.putExtra("studentName", student.getName());
            intent.putExtra("studentSport", student.getSport());
            intent.putExtra("studentSession", student.getSession());

            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return studentList != null ? studentList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtDetails, txtAttendance;
        CardView cardView;
        android.widget.ImageView imgCall;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtName);
            txtDetails = itemView.findViewById(R.id.txtDetails);
            txtAttendance = itemView.findViewById(R.id.txtAttendance);
            cardView = itemView.findViewById(R.id.cardView);
            imgCall = itemView.findViewById(R.id.imgCall);
        }
    }
}

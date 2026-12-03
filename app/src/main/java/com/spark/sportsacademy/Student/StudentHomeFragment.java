package com.spark.sportsacademy.Student;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.bumptech.glide.Glide;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.spark.sportsacademy.Model.AnnouncementModel;
import com.spark.sportsacademy.Model.MiscFeeModel;
import com.spark.sportsacademy.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StudentHomeFragment extends Fragment {

    private TextView tvStudentName, tvStudentRole, tvAttendancePercent;
    private TextView tvFeeRemaining, tvFeePaid, tvFeeDueDate, tvFromDate, tvToDate;
    private ProgressBar pbAttendance;
    private LinearLayout llMiscFeesContainer, llActivitiesContainer, llMiscHeader;
    private TextView btnviewall;
    private ImageView imgProfile;
    
    private double baseRemainingFees = 0;
    private double miscPendingFees = 0;
    private String lastAcademyFeeDate = null;
    private String playerNodeDueDate = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_student_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        tvStudentName = view.findViewById(R.id.tvStudentName);
        tvStudentRole = view.findViewById(R.id.tvStudentRole);
        tvAttendancePercent = view.findViewById(R.id.tvAttendancePercent);
        pbAttendance = view.findViewById(R.id.pbAttendance);
        
        tvFeeRemaining = view.findViewById(R.id.tvFeeRemaining);
        tvFeePaid = view.findViewById(R.id.tvFeePaid);
        tvFeeDueDate = view.findViewById(R.id.tvFeeDueDate);
        tvFromDate = view.findViewById(R.id.tvFromDate);
        tvToDate = view.findViewById(R.id.tvToDate);
        
        llMiscFeesContainer = view.findViewById(R.id.llMiscFeesContainer);
        llActivitiesContainer = view.findViewById(R.id.llActivitiesContainer);
        llMiscHeader = view.findViewById(R.id.llMiscHeader);
        btnviewall = view.findViewById(R.id.btnviewall);
        imgProfile = view.findViewById(R.id.imgProfile);

        // Navigation listeners
        if (btnviewall != null) {
            btnviewall.setOnClickListener(v -> {
                if (getActivity() instanceof StudentDashboardActivity) {
                    ((StudentDashboardActivity) getActivity()).bottomNavigationView.setSelectedItemId(R.id.nav_student_activities);
                }
            });
        }

        View btnEditProfile = view.findViewById(R.id.btnEditProfile);
        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), com.spark.sportsacademy.EditProfileActivity.class);
            startActivity(intent);
        });

        setupFirebase();
    }

    private void setupFirebase() {
        SharedPreferences sp = requireContext().getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        String phone = sp.getString("userId", null);

        if (phone != null) {
             // 1. Fetch Profile and Base Fees
             DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Players");
             ref.orderByChild("phone").equalTo(phone).addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                         for (DataSnapshot playerSnap : snapshot.getChildren()) {
                             String name = playerSnap.child("name").getValue(String.class);
                             String sport = playerSnap.child("sport").getValue(String.class);
                             String profileUrl = playerSnap.child("profileUrl").getValue(String.class);
                             
                             Object remaining = playerSnap.child("remainingFees").getValue();
                             Object paid = playerSnap.child("paidFees").getValue();
                             String feeDueDate = playerSnap.child("feeDueDate").getValue(String.class);
                             
                             // Check Active Status
                             Boolean isActive = playerSnap.child("active").getValue(Boolean.class);
                             if (isActive != null && !isActive) {
                                 // Student is Inactive
                                 tvStudentName.setText(name != null ? name : "Student");
                                 tvStudentRole.setText("Inactive Account");
                                 tvStudentRole.setTextColor(android.graphics.Color.RED);
                                 
                                 tvFeeRemaining.setText("Inactive");
                                 tvFeePaid.setText("-");
                                 tvFeeDueDate.setText("Account Deactivated");
                                 
                                 if (llMiscFeesContainer != null) llMiscFeesContainer.setVisibility(View.GONE);
                                 if (llActivitiesContainer != null) llActivitiesContainer.setVisibility(View.GONE);
                                 if (llMiscHeader != null) llMiscHeader.setVisibility(View.GONE);
                                 if (pbAttendance != null) pbAttendance.setVisibility(View.GONE);
                                 if (tvAttendancePercent != null) tvAttendancePercent.setText("Access Restricted");
                                 
                                 if (isAdded() && profileUrl != null && !profileUrl.isEmpty()) {
                                     Glide.with(StudentHomeFragment.this)
                                             .load(profileUrl)
                                             .placeholder(R.drawable.ic_profile)
                                             .circleCrop()
                                             .into(imgProfile);
                                 }
                                 return; // Stop processing
                             } else {
                                 // Student is Active - Ensure Visibility
                                 if (llMiscFeesContainer != null) llMiscFeesContainer.setVisibility(View.VISIBLE);
                                 if (llActivitiesContainer != null) llActivitiesContainer.setVisibility(View.VISIBLE);
                                 // llMiscHeader visibility is managed by fetchMiscFees
                                 if (pbAttendance != null) pbAttendance.setVisibility(View.VISIBLE);
                                 if (tvStudentRole != null) tvStudentRole.setTextColor(getResources().getColor(R.color.colorPrimary)); // or default color
                             }

                             baseRemainingFees = parseDouble(remaining);
                             tvFeePaid.setText("₹" + (paid != null ? String.valueOf(paid) : "0"));
                             
                             tvStudentName.setText(name != null ? name : "Student");
                             tvStudentRole.setText(sport != null ? sport : "-");

                             playerNodeDueDate = playerSnap.child("feeDueDate").getValue(String.class);
                             String fromDate = playerSnap.child("fromDate").getValue(String.class);
                             String toDate = playerSnap.child("toDate").getValue(String.class);
                             String feeType = playerSnap.child("feeType").getValue(String.class);

                             updateDueDateText();
                             processDateCycle(fromDate, toDate, feeType);

                             if (isAdded() && profileUrl != null && !profileUrl.isEmpty()) {
                                 Glide.with(StudentHomeFragment.this)
                                         .load(profileUrl)
                                         .placeholder(R.drawable.ic_profile)
                                         .circleCrop()
                                         .into(imgProfile);
                             }

                             updateTotalRemainingDisplay();
                             return; 
                         }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) { }
             });

             fetchAttendance(phone);
             fetchMiscFees(phone);
             fetchNotices();
        }
    }

    private double parseDouble(Object obj) {
        if (obj == null) return 0;
        try {
            return Double.parseDouble(String.valueOf(obj));
        } catch (Exception e) {
            return 0;
        }
    }

    private void updateTotalRemainingDisplay() {
        double total = baseRemainingFees + miscPendingFees;
        tvFeeRemaining.setText("₹" + (int)total);
        updateDueDateText();
    }

    private void fetchAttendance(String phone) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        String year = new java.text.SimpleDateFormat("yyyy", java.util.Locale.ENGLISH).format(cal.getTime());
        String month = new java.text.SimpleDateFormat("MMM", java.util.Locale.ENGLISH).format(cal.getTime());

        DatabaseReference attRef = FirebaseDatabase.getInstance().getReference("StudentAttendance")
                .child(phone).child(year).child(month);
        
        attRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isAdded()) return;

                int present = 0;
                int totalClasses = 0;

                if (snapshot.exists()) {
                    for (DataSnapshot daySnap : snapshot.getChildren()) {
                        String status = daySnap.getValue(String.class);
                        if (status != null) {
                            status = status.trim();
                            if (status.equalsIgnoreCase("Present")) {
                                present++;
                                totalClasses++; 
                            } else if (status.equalsIgnoreCase("Absent")) {
                                totalClasses++;
                            }
                        }
                    }
                }

                int percent = (totalClasses > 0) ? (int) (((float) present / totalClasses) * 100) : 0;
                tvAttendancePercent.setText(percent + "% this month");
                pbAttendance.setProgress(percent);
                
                if (percent >= 75) {
                    pbAttendance.setProgressTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#4CAF50")));
                    tvAttendancePercent.setTextColor(android.graphics.Color.parseColor("#4CAF50"));
                } else if (percent >= 50) {
                    pbAttendance.setProgressTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FF9800")));
                    tvAttendancePercent.setTextColor(android.graphics.Color.parseColor("#FF9800"));
                } else {
                    pbAttendance.setProgressTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#F44336")));
                    tvAttendancePercent.setTextColor(android.graphics.Color.parseColor("#F44336"));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    private void fetchMiscFees(String phone) {
        DatabaseReference miscRef = FirebaseDatabase.getInstance().getReference("fees").child("miscfee");
        miscRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isAdded()) return;
                llMiscFeesContainer.removeAllViews();
                List<MiscFeeModel> playerFees = new ArrayList<>();
                miscPendingFees = 0;

                for (DataSnapshot titleSnap : snapshot.getChildren()) {
                    if (titleSnap.hasChild(phone)) {
                        DataSnapshot studentFeeSnap = titleSnap.child(phone);
                        MiscFeeModel fee = studentFeeSnap.getValue(MiscFeeModel.class);
                        if (fee != null) {
                            String status = studentFeeSnap.child("status").getValue(String.class);
                            fee.setDescription(status); // Using description field temporarily for status in view logic
                            
                            // Only show if NOT Paid
                            if (!"Paid".equalsIgnoreCase(status)) {
                                playerFees.add(fee);
                                miscPendingFees += parseDouble(fee.getAmount());
                            }
                        }
                    }
                }

                updateTotalRemainingDisplay();

                if (playerFees.isEmpty()) {
                    if (llMiscHeader != null) llMiscHeader.setVisibility(View.GONE);
                } else {
                    if (llMiscHeader != null) llMiscHeader.setVisibility(View.VISIBLE);
                }

                // Sort by timestamp (newest first)
                Collections.sort(playerFees, (f1, f2) -> Long.compare(f2.getTimestamp(), f1.getTimestamp()));

                int count = 0;
                for (MiscFeeModel fee : playerFees) {
                    if (count >= 2) break;
                    addMiscFeeView(fee);
                    count++;
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    private void addMiscFeeView(MiscFeeModel fee) {
        View view = getLayoutInflater().inflate(R.layout.item_misc_fee_card, llMiscFeesContainer, false);
        TextView tvTitle = view.findViewById(R.id.tvFeeTitle);
        TextView tvAmount = view.findViewById(R.id.tvFeeAmount);
        TextView tvStatus = view.findViewById(R.id.tvFeeStatus);
        
        tvTitle.setText(fee.getTitle());
        tvAmount.setText("₹" + fee.getAmount());

        // Navigate to Fee Fragment when clicking the card
        view.setOnClickListener(v -> {
            if (getActivity() instanceof StudentDashboardActivity) {
                ((StudentDashboardActivity) getActivity()).bottomNavigationView.setSelectedItemId(R.id.nav_student_fees);
            }
        });
        
        String status = fee.getDescription() != null ? fee.getDescription() : "Paid";
        
        if ("Paid".equalsIgnoreCase(status)) {
            tvStatus.setText("Paid");
            tvStatus.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#10B981")));
            tvStatus.setClickable(false);
        } else {
            tvStatus.setText("Pending");
            tvStatus.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#F59E0B")));
            tvStatus.setClickable(false);
        }
        
        llMiscFeesContainer.addView(view);
    }

    private void fetchNotices() {
        DatabaseReference noticeRef = FirebaseDatabase.getInstance().getReference("Notice");
        noticeRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isAdded()) return;
                llActivitiesContainer.removeAllViews();
                List<AnnouncementModel> notices = new ArrayList<>();

                for (DataSnapshot noticeSnap : snapshot.getChildren()) {
                    AnnouncementModel notice = noticeSnap.getValue(AnnouncementModel.class);
                    if (notice != null) {
                        notices.add(notice);
                    }
                }

                Collections.reverse(notices);

                int count = 0;
                for (AnnouncementModel notice : notices) {
                    if (count >= 2) break;
                    addActivityView(notice);
                    count++;
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    private void addActivityView(AnnouncementModel notice) {
        View view = getLayoutInflater().inflate(R.layout.item_activity_card, llActivitiesContainer, false);
        TextView tvTitle = view.findViewById(R.id.tvActivityTitle);
        TextView tvDate = view.findViewById(R.id.tvActivityDate);
        TextView tvDesc = view.findViewById(R.id.tvActivityDesc);
        
        tvTitle.setText(notice.getTitle());
        tvDate.setText(notice.getDate());
        if (tvDesc != null) tvDesc.setText(notice.getDescription());
        
        llActivitiesContainer.addView(view);
    }

    private void updateDueDateText() {
        if (tvFeeDueDate == null) return;

        if (playerNodeDueDate != null && !playerNodeDueDate.isEmpty() && baseRemainingFees > 0) {
            tvFeeDueDate.setText("Due: " + playerNodeDueDate);
        } else {
            tvFeeDueDate.setText("");
        }
    }

    private void calculateDueDate(String lastPaymentDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date date = sdf.parse(lastPaymentDate);
            if (date != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(date);
                
                // Add 30 days logic as requested
                cal.add(Calendar.DAY_OF_MONTH, 30);
                
                SimpleDateFormat displaySdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                String dueDateStr = displaySdf.format(cal.getTime());
                
                if (tvFeeDueDate != null) {
                    tvFeeDueDate.setText("Due: " + dueDateStr);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void processDateCycle(String from, String to, String type) {
        if (from == null || to == null || from.isEmpty() || to.isEmpty()) {
            if (tvFromDate != null) tvFromDate.setText("From: " + (from != null ? from : "- -"));
            if (tvToDate != null) tvToDate.setText("To: " + (to != null ? to : "- -"));
            return;
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
            Date toDateObj = sdf.parse(to);
            
            Calendar todayCal = Calendar.getInstance();
            todayCal.set(Calendar.HOUR_OF_DAY, 0);
            todayCal.set(Calendar.MINUTE, 0);
            todayCal.set(Calendar.SECOND, 0);
            todayCal.set(Calendar.MILLISECOND, 0);
            Date todayDate = todayCal.getTime();

            if (toDateObj != null && toDateObj.before(todayDate)) {
                // Current period is over, calculate next one
                Calendar cal = Calendar.getInstance();
                cal.setTime(toDateObj);
                cal.add(Calendar.DAY_OF_MONTH, 1);
                Date nextFrom = cal.getTime();

                // Add duration based on feeType
                if ("Quarterly".equalsIgnoreCase(type)) {
                    cal.add(Calendar.MONTH, 3);
                } else if ("Yearly".equalsIgnoreCase(type)) {
                    cal.add(Calendar.YEAR, 1);
                } else {
                    cal.add(Calendar.MONTH, 1); // Default to Monthly
                }
                cal.add(Calendar.DAY_OF_MONTH, -1);
                Date nextTo = cal.getTime();

                if (tvFromDate != null) tvFromDate.setText("From: " + sdf.format(nextFrom));
                if (tvToDate != null) tvToDate.setText("To: " + sdf.format(nextTo));
            } else {
                if (tvFromDate != null) tvFromDate.setText("From: " + from);
                if (tvToDate != null) tvToDate.setText("To: " + to);
            }
        } catch (Exception e) {
            if (tvFromDate != null) tvFromDate.setText("From: " + from);
            if (tvToDate != null) tvToDate.setText("To: " + to);
        }
    }
}

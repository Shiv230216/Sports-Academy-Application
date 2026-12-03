package com.spark.sportsacademy;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.spark.sportsacademy.Adapter.AnnouncementAdapter;
import com.spark.sportsacademy.Coach.AddStudentActivity;
import com.spark.sportsacademy.Model.AnnouncementModel;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private CardView cardTotalPlayers, cardActiveTrainers, cardGrossEarnings, cardTotalExpenses, cardRecentView;
    private View cardPaidStudents, cardUnpaidStudents;
    private CardView btnAddPlayer, btnShareLink, btnAddFee, btnCoachExpenses;
    private Button btnViewAllActivity;
    private RecyclerView rvRecentActivity;

    private TextView playerCountText, trainerCountText, paidStudentCountText, unpaidStudentCountText, textGrossEarningValue, textTotalExpensesValue, textTotalGrossValue;
    private TextView textSelectedMonthShort;
    private ImageView btnPrevMonth, btnNextMonth;
    
    private Calendar selectedFilterCalendar = Calendar.getInstance();
    private SimpleDateFormat monthShortFormat = new SimpleDateFormat("MMM", Locale.getDefault());
    private SimpleDateFormat dbMonthFormat = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
    private AnnouncementAdapter announcementAdapter;
    private List<AnnouncementModel> recentAnnouncements;

    private DatabaseReference playersRef, trainersRef, earningsRef;
    private String academyId;

    public HomeFragment() {}

    public static HomeFragment newInstance() {
        return new HomeFragment();
    }

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        requireActivity().getWindow().setStatusBarColor(getResources().getColor(R.color.colorPrimary));


        academyId = requireContext()
                .getSharedPreferences("academy_session", Context.MODE_PRIVATE)
                .getString("academyId", null);

        if (academyId == null) {
            Toast.makeText(getContext(), "Session expired. Please login again.", Toast.LENGTH_LONG).show();
            return view;
        }


        playersRef = FirebaseDatabase.getInstance().getReference("Players");
        trainersRef = FirebaseDatabase.getInstance().getReference("Trainers");
        earningsRef = FirebaseDatabase.getInstance().getReference("fees").child("earnings");


        cardTotalPlayers = view.findViewById(R.id.card_total_players);
        cardActiveTrainers = view.findViewById(R.id.card_active_trainers);
        cardPaidStudents = view.findViewById(R.id.card_paid_students);
        cardUnpaidStudents = view.findViewById(R.id.card_unpaid_students);
        cardGrossEarnings = view.findViewById(R.id.card_gross_earnings);
        cardTotalExpenses = view.findViewById(R.id.card_total_expenses);
        cardRecentView = view.findViewById(R.id.card_recent_view);

        btnAddPlayer = view.findViewById(R.id.btn_add_player);
        btnShareLink = view.findViewById(R.id.btn_share_link);
        btnAddFee = view.findViewById(R.id.btn_add_fee);
        btnCoachExpenses = view.findViewById(R.id.btn_coach_expenses);
        btnViewAllActivity = view.findViewById(R.id.tv_view_all_activity);

        playerCountText = view.findViewById(R.id.playercounttext);
        trainerCountText = view.findViewById(R.id.trainercounttext);
        paidStudentCountText = view.findViewById(R.id.paidstudentcounttext);
        unpaidStudentCountText = view.findViewById(R.id.unpaidstudentcounttext);
        textGrossEarningValue = view.findViewById(R.id.text_gross_earning_value);
        textTotalGrossValue = view.findViewById(R.id.text_total_earning_value); // New binding

        textTotalExpensesValue = view.findViewById(R.id.text_total_expense_value_home);
        
        textSelectedMonthShort = view.findViewById(R.id.text_selected_month_short);
        btnPrevMonth = view.findViewById(R.id.btn_prev_month);
        btnNextMonth = view.findViewById(R.id.btn_next_month);

        // === RecyclerView Setup ===
        rvRecentActivity = view.findViewById(R.id.rv_recent_activity);
        rvRecentActivity.setLayoutManager(new LinearLayoutManager(getActivity()));
        rvRecentActivity.setNestedScrollingEnabled(false);

        recentAnnouncements = new ArrayList<>();

        announcementAdapter = new AnnouncementAdapter(getActivity(), recentAnnouncements);
        rvRecentActivity.setAdapter(announcementAdapter);

        setupLivePlayerCount(); // Now handles Paid/Unpaid too
        setupLiveTrainerCount();
        setupLiveGrossEarnings();
        loadLatestAnnouncements();
        updateMonthDisplayCurrent();

        btnPrevMonth.setOnClickListener(v -> {
            selectedFilterCalendar.add(Calendar.MONTH, -1);
            updateMonthDisplayCurrent();
            setupLivePlayerCount(); // Refresh counts
        });

        btnNextMonth.setOnClickListener(v -> {
            selectedFilterCalendar.add(Calendar.MONTH, 1);
            updateMonthDisplayCurrent();
            setupLivePlayerCount(); // Refresh counts
        });

        btnViewAllActivity.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), RecentViewActivity.class);
            intent.putExtra("academyId", academyId);
            startActivity(intent);
        });
        cardActiveTrainers.setOnClickListener(v -> loadFragment(new TrainerFragment(), "Active Trainers"));
        cardTotalPlayers.setOnClickListener(v -> loadFragment(new PlayerFragment(), "Total Players"));
        
        cardPaidStudents.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), FeeStatusReportActivity.class);
            intent.putExtra("academyId", academyId);
            intent.putExtra("selectedMonth", dbMonthFormat.format(selectedFilterCalendar.getTime()));
            intent.putExtra("filterStatus", "Paid");
            startActivity(intent);
        });

        cardUnpaidStudents.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), FeeStatusReportActivity.class);
            intent.putExtra("academyId", academyId);
            intent.putExtra("selectedMonth", dbMonthFormat.format(selectedFilterCalendar.getTime()));
            intent.putExtra("filterStatus", "Pending");
            startActivity(intent);
        });

        cardGrossEarnings.setOnClickListener(v -> openActivity(GrossEarningsActivity.class, "Gross Earnings"));
        cardTotalExpenses.setOnClickListener(v -> openActivity(TotalExpensesActivity.class, "Total Expenses"));
        
        // Total Revenue Click
        view.findViewById(R.id.card_total_revenue).setOnClickListener(v -> openActivity(GrossEarningsActivity.class, "Total Revenue"));
        
        // Quick Action Click Listeners
        btnAddPlayer.setOnClickListener(v -> openActivity(AddStudentActivity.class, "Add Player"));
        btnAddFee.setOnClickListener(v -> openActivity(AddMiscFeeActivity.class, "Add Miscellaneous Fee"));
        btnCoachExpenses.setOnClickListener(v -> openActivity(CoachPayoutReportActivity.class, "Coach Payout Report"));
        btnShareLink.setOnClickListener(v -> shareAcademyLink());

        return view;
    }

    private void updateMonthDisplayCurrent() {
        if (textSelectedMonthShort != null) {
            textSelectedMonthShort.setText(monthShortFormat.format(selectedFilterCalendar.getTime()).toUpperCase());
        }
    }

    private void loadLatestAnnouncements() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Notice");
        ref.limitToLast(2).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                recentAnnouncements.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    AnnouncementModel model = ds.getValue(AnnouncementModel.class);
                    if (model != null) {
                        recentAnnouncements.add(0, model);
                    }
                }
                announcementAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load notices", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        setupLiveGrossEarnings();
    }

    private void setupLiveGrossEarnings() {
        // Fetch earnings from fees/earnings structure (ALL months)
        earningsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int totalFromEarnings = 0;

                // Iterate through all earning titles (ALL months)
                for (DataSnapshot titleSnapshot : snapshot.getChildren()) {
                    String academyIdFromDb = titleSnapshot.child("academyId").getValue(String.class);
                    
                    // Only count earnings for this academy
                    if (academyIdFromDb != null && academyIdFromDb.equals(academyId)) {
                        String amountStr = titleSnapshot.child("amount").getValue(String.class);
                        if (amountStr != null && !amountStr.isEmpty()) {
                            try {
                                // Remove any non-digit characters
                                amountStr = amountStr.replaceAll("[^\\d]", "");
                                if (!amountStr.isEmpty()) {
                                    totalFromEarnings += Integer.parseInt(amountStr);
                                }
                            } catch (NumberFormatException e) {
                                // Skip invalid amounts
                            }
                        }
                    }
                }

                // Now load paid amounts from players and misc fees (ALL months)
                loadAllPaidAmountsFromPlayers(totalFromEarnings);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                textGrossEarningValue.setText("₹ 0");
            }
        });
    }

    private void loadAllPaidAmountsFromPlayers(int totalFromEarnings) {
        DatabaseReference playersRef = FirebaseDatabase.getInstance().getReference("Players");
        playersRef.orderByChild("academyId").equalTo(academyId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        int totalPaidAmount = 0;
                        List<String> playerPhones = new ArrayList<>();

                        for (DataSnapshot child : snapshot.getChildren()) {
                            // 1. Get Paid Fees
                            try {
                                Object paidFeesObj = child.child("paidFees").getValue();
                                if (paidFeesObj != null) {
                                    String paidFees = String.valueOf(paidFeesObj).replaceAll("[^\\d]", "");
                                    if (!paidFees.isEmpty()) {
                                        totalPaidAmount += Integer.parseInt(paidFees);
                                    }
                                }
                            } catch (Exception ignored) { }

                            // 2. Collect Phone Number for Misc Fees
                            try {
                                String phone = child.child("phone").getValue(String.class);
                                if (phone != null && !phone.isEmpty()) {
                                    playerPhones.add(phone);
                                }
                            } catch (Exception ignored) {}
                        }

                        // Now fetch ALL misc fees for these players
                        loadAllMiscFeesForPlayers(totalFromEarnings, totalPaidAmount, playerPhones);
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        updateTotalEarningsDisplay(totalFromEarnings);
                    }
                });
    }

    private void loadAllMiscFeesForPlayers(int earningsTotal, int paidFeesTotal, List<String> playerPhones) {
        if (playerPhones.isEmpty()) {
            updateTotalEarningsDisplay(earningsTotal + paidFeesTotal);
            return;
        }

        DatabaseReference feesRef = FirebaseDatabase.getInstance().getReference("fees").child("miscfee");
        final int[] completedCount = {0};
        final int[] totalMiscFees = {0};
        final int totalPlayers = playerPhones.size();

        for (String phone : playerPhones) {
            feesRef.child(phone).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    for (DataSnapshot feeSnapshot : snapshot.getChildren()) {
                        try {
                            // Get only PAID misc fees (no month filter for all-time total)
                            String feeStatus = feeSnapshot.child("status").getValue(String.class);
                            
                            if ("Paid".equalsIgnoreCase(feeStatus)) {
                                String amountStr = feeSnapshot.child("amount").getValue(String.class);
                                if (amountStr != null) {
                                    amountStr = amountStr.replaceAll("[^\\d]", "");
                                    if (!amountStr.isEmpty()) {
                                        totalMiscFees[0] += Integer.parseInt(amountStr);
                                    }
                                }
                            }
                        } catch (Exception ignored) { }
                    }
                    
                    checkCompletion();
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    checkCompletion();
                }

                private void checkCompletion() {
                    completedCount[0]++;
                    if (completedCount[0] == totalPlayers) {
                        int grandTotalTemp = earningsTotal + paidFeesTotal + totalMiscFees[0];
                        subtractExpenses(grandTotalTemp);
                    }
                }
            });
        }
    }

    private void subtractExpenses(int totalGrossEarning) {
        DatabaseReference expensesRef = FirebaseDatabase.getInstance().getReference("fees").child("expenses");
        expensesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int totalExpenses = 0;
                for (DataSnapshot data : snapshot.getChildren()) {
                    String accId = data.child("academyId").getValue(String.class);
                    if (accId != null && accId.equals(academyId)) {
                        String amountStr = data.child("amount").getValue(String.class);
                        if (amountStr != null) {
                            try {
                                amountStr = amountStr.replaceAll("[^\\d]", "");
                                if (!amountStr.isEmpty()) {
                                    totalExpenses += Integer.parseInt(amountStr);
                                }
                            } catch (Exception ignored) {}
                        }
                    }
                }
                
                // Update views
                if (textTotalExpensesValue != null) {
                   textTotalExpensesValue.setText("₹ " + totalExpenses);
                }
                if (textTotalGrossValue != null) {
                    textTotalGrossValue.setText("₹ " + totalGrossEarning);
                }

                int netTotal = totalGrossEarning - totalExpenses;
                updateTotalEarningsDisplay(netTotal);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (textTotalExpensesValue != null) {
                   textTotalExpensesValue.setText("₹ 0");
                }
                if (textTotalGrossValue != null) {
                    textTotalGrossValue.setText("₹ " + totalGrossEarning);
                }
                updateTotalEarningsDisplay(totalGrossEarning);
            }
        });
    }

    private void updateTotalEarningsDisplay(int total) {
        if (!isAdded() || getContext() == null) return;
        
        textGrossEarningValue.setText("₹ " + total);
        
        // Save to SharedPreferences for persistence
        SharedPreferences prefs = getContext().getSharedPreferences("academy_prefs", Context.MODE_PRIVATE);
        prefs.edit().putInt("gross_earning_value", total).apply();
    }

    private void setupLivePlayerCount() {
        String filterMonth = dbMonthFormat.format(selectedFilterCalendar.getTime());
        
        // 1. Get Total Players
        playersRef.orderByChild("academyId").equalTo(academyId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        int totalPlayers = (int) snapshot.getChildrenCount();
                        playerCountText.setText(String.valueOf(totalPlayers));
                        
                        // Identify students with an academic balance
                        java.util.Set<String> playersWithBalance = new java.util.HashSet<>();
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            try {
                                Object remObj = ds.child("remainingFees").getValue();
                                if (remObj != null) {
                                    String remStr = String.valueOf(remObj).replaceAll("[^\\d]", "");
                                    if (!remStr.isEmpty() && Integer.parseInt(remStr) > 0) {
                                        String phone = ds.child("phone").getValue(String.class);
                                        if (phone != null) playersWithBalance.add(phone);
                                    }
                                }
                            } catch (Exception ignored) {}
                        }
                        
                        // 2. Fetch Paid/Unpaid counts from fees node
                        fetchFeeStatusesForMonth(filterMonth, playersWithBalance);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        playerCountText.setText("0");
                    }
                });
    }

    private void fetchFeeStatusesForMonth(String filterMonth, java.util.Set<String> playersWithBalance) {
        DatabaseReference feesRef = FirebaseDatabase.getInstance().getReference("fees");
        
        feesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int paidCount = 0;
                
                // Set to track students already counted for this month
                java.util.Set<String> paidPhones = new java.util.HashSet<>();
                java.util.Set<String> unpaidPhones = new java.util.HashSet<>(playersWithBalance);

                // Check miscfee
                DataSnapshot miscSnap = snapshot.child("miscfee");
                for (DataSnapshot titleSnap : miscSnap.getChildren()) {
                    for (DataSnapshot playerFeeSnap : titleSnap.getChildren()) {
                        String accId = playerFeeSnap.child("academyId").getValue(String.class);
                        String month = playerFeeSnap.child("month").getValue(String.class);
                        String status = playerFeeSnap.child("status").getValue(String.class);
                        String phone = playerFeeSnap.child("playerPhone").getValue(String.class);

                        if (academyId.equals(accId) && filterMonth.equals(month)) {
                            if ("Paid".equalsIgnoreCase(status) || "Completed".equalsIgnoreCase(status)) {
                                paidPhones.add(phone);
                            } else if ("Pending".equalsIgnoreCase(status)) {
                                unpaidPhones.add(phone);
                            }
                        }
                    }
                }

                // Check earnings (for Academy fees mapped to players)
                DataSnapshot earnSnap = snapshot.child("earnings");
                for (DataSnapshot earnItem : earnSnap.getChildren()) {
                    String accId = earnItem.child("academyId").getValue(String.class);
                    String month = earnItem.child("month").getValue(String.class);
                    String status = earnItem.child("status").getValue(String.class);
                    String phone = earnItem.child("playerPhone").getValue(String.class);
                    if (phone == null) phone = earnItem.child("studentPhone").getValue(String.class);

                    if (academyId.equals(accId) && filterMonth.equals(month) && phone != null) {
                        if ("Paid".equalsIgnoreCase(status) || "Completed".equalsIgnoreCase(status)) {
                            paidPhones.add(phone);
                        } else if ("Pending".equalsIgnoreCase(status)) {
                            unpaidPhones.add(phone);
                        }
                    }
                }

                // If a student is both paid and unpaid (multiple fees), we prioritize "Unpaid" for visibility?
                // Or just count them independently. Usually, if they have ANY pending fee, they are "Unpaid" for that month.
                // But let's follow the user's logic: if record is completed -> paid list, if pending -> unpaid list.
                // This might mean a student appears in both if they have multiple fees.
                
                paidStudentCountText.setText(String.valueOf(paidPhones.size()));
                unpaidStudentCountText.setText(String.valueOf(unpaidPhones.size()));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                paidStudentCountText.setText("0");
                unpaidStudentCountText.setText("0");
            }
        });
    }

    private void setupLiveTrainerCount() {
        trainersRef.orderByChild("academyId").equalTo(academyId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        trainerCountText.setText(String.valueOf(snapshot.getChildrenCount()));
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        trainerCountText.setText("0");
                    }
                });
    }

    private void openActivity(Class<?> cls, String message) {
        Toast.makeText(getActivity(), message, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(getActivity(), cls);
        intent.putExtra("academyId", academyId);
        startActivity(intent);
    }

    private void loadFragment(Fragment fragment, String message) {
        Toast.makeText(getActivity(), message, Toast.LENGTH_SHORT).show();
        
        Bundle bundle = fragment.getArguments();
        if (bundle == null) bundle = new Bundle();
        bundle.putString("academyId", academyId);
        fragment.setArguments(bundle);

        FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }

    private void shareAcademyLink() {
        String shareText = "🚀 Join our Sports Academy!\n\n" +
                "Register here: https://player-register-form.netlify.app/\n" +
                "" + academyId + "\n\n";

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        startActivity(Intent.createChooser(shareIntent, "Share Registration Link"));
    }
}

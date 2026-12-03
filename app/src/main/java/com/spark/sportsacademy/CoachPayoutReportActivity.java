package com.spark.sportsacademy;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;
import com.spark.sportsacademy.Adapter.CoachPayoutReportAdapter;
import com.spark.sportsacademy.Model.CoachPayoutReportModel;
import com.spark.sportsacademy.Model.Trainer;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
public class CoachPayoutReportActivity extends AppCompatActivity {
    private static final String TAG = "PayoutReport";
    private ImageView ivBack;
    private Spinner spinnerMonthSelector, spinnerYearSelector;
    private TextView tvTotalAcademyPayout;
    private RecyclerView rvPayoutReport;
    private CoachPayoutReportAdapter adapter;
    private List<CoachPayoutReportModel> reportList;
    private ExtendedFloatingActionButton fabDownload;
    private DatabaseReference trainersRef, attendanceRef, expensesRef, sessionsRef, earningsRef;
    private String academyId;
    private String selectedYear = String.valueOf(Calendar.getInstance().get(Calendar.YEAR));
    private final String[] monthAbbreviations = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
    private String selectedMonthAbbr = "Jan";
    private String selectedMonthFull = "January";
    private android.app.ProgressDialog progressDialog; // Add ProgressDialog
    private com.google.android.material.button.MaterialButtonToggleGroup toggleReportType;
    private com.google.android.material.button.MaterialButton btnSessionWise, btnMonthlyWise;
    private String currentReportType = "Session"; // "Session" or "Monthly"

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_coach_payout_report);

        // Sync Status Bar color to carbon black
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(0xFF1C1C1E); // Carbon black
        }

        // Init Progress Dialog
        progressDialog = new android.app.ProgressDialog(this);
        progressDialog.setMessage("Loading Payout Report...");
        progressDialog.setCancelable(false);

        ivBack = findViewById(R.id.ivBack);
        spinnerMonthSelector = findViewById(R.id.spinnerMonthSelector);
        spinnerYearSelector = findViewById(R.id.spinnerYearSelector);
        toggleReportType = findViewById(R.id.toggleReportType);
        btnSessionWise = findViewById(R.id.btnSessionWise);
        btnMonthlyWise = findViewById(R.id.btnMonthlyWise);
        tvTotalAcademyPayout = findViewById(R.id.tvTotalAcademyPayout);
        rvPayoutReport = findViewById(R.id.rvPayoutReport);
        fabDownload = findViewById(R.id.fabDownload);
        ivBack.setOnClickListener(v -> finish());
        SharedPreferences sp = getSharedPreferences("academy_session", Context.MODE_PRIVATE);
        academyId = sp.getString("academyId", null);
        if (academyId == null) {
            Toast.makeText(this, "Session expired", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        trainersRef = FirebaseDatabase.getInstance().getReference("Trainers");
        attendanceRef = FirebaseDatabase.getInstance().getReference("attendance");
        expensesRef = FirebaseDatabase.getInstance().getReference("fees").child("expenses");
        earningsRef = FirebaseDatabase.getInstance().getReference("fees").child("earnings");
        sessionsRef = FirebaseDatabase.getInstance().getReference("SessionAttendance");
        reportList = new ArrayList<>();
        adapter = new CoachPayoutReportAdapter(reportList, (model, newStatus) -> {
            savePayoutStatus(model, newStatus);
        });
        rvPayoutReport.setLayoutManager(new LinearLayoutManager(this));
        rvPayoutReport.setAdapter(adapter);
        setupMonthSpinner();
        setupYearSpinner();
        setupReportToggle();
        fabDownload.setOnClickListener(v -> createPdfReport());
        // calculateTotalPayout(); // Called inside loadReport now
    }
    
    private void setupReportToggle() {
        toggleReportType.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btnSessionWise) {
                    currentReportType = "Session";
                } else if (checkedId == R.id.btnMonthlyWise) {
                    currentReportType = "Monthly";
                }
                loadReport(selectedMonthAbbr);
            }
        });
        // Default selection
        toggleReportType.check(R.id.btnSessionWise);
    }
    private void setupMonthSpinner() {
        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};

        // Custom adapter for black text
        ArrayAdapter<String> monthAdapter =
                new ArrayAdapter<>(this, R.layout.spinner_item_black, months);
        monthAdapter.setDropDownViewResource(R.layout.spinner_dropdown_black);

        spinnerMonthSelector.setAdapter(monthAdapter);

        int currentMonth = Calendar.getInstance().get(Calendar.MONTH);
        spinnerMonthSelector.setSelection(currentMonth);

        spinnerMonthSelector.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedMonthAbbr = monthAbbreviations[position];
                selectedMonthFull = months[position];
                loadReport(selectedMonthAbbr);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupYearSpinner() {
        List<String> years = new ArrayList<>();
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        for (int i = currentYear - 2; i <= currentYear + 1; i++) {
            years.add(String.valueOf(i));
        }

        ArrayAdapter<String> yearAdapter =
                new ArrayAdapter<>(this, R.layout.spinner_item_black, years);
        yearAdapter.setDropDownViewResource(R.layout.spinner_dropdown_black);

        spinnerYearSelector.setAdapter(yearAdapter);
        spinnerYearSelector.setSelection(years.indexOf(selectedYear));

        spinnerYearSelector.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedYear = years.get(position);
                loadReport(selectedMonthAbbr);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }
    private void loadReport(String monthAbbr) {
        progressDialog.show(); // Show Loading
        reportList.clear();
        adapter.notifyDataSetChanged();
        calculateTotalPayout();
        trainersRef.orderByChild("academyId").equalTo(academyId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!snapshot.exists()) {
                            progressDialog.dismiss();
                            Toast.makeText(CoachPayoutReportActivity.this, "No trainers found", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        final long totalTrainers = snapshot.getChildrenCount();
                        final AtomicInteger processedCount = new AtomicInteger(0);

                        for (DataSnapshot ds : snapshot.getChildren()) {
                            Trainer trainer = ds.getValue(Trainer.class);
                            
                            // Filter logic based on Report Type
                            if (trainer != null) {
                                boolean isMonthlyCoach = "Monthly".equalsIgnoreCase(trainer.getRateType());
                                boolean isSessionCoach = !"Monthly".equalsIgnoreCase(trainer.getRateType()); // Session or Per Day

                                if ("Monthly".equals(currentReportType) && isMonthlyCoach) {
                                    processMonthlyCoach(trainer, monthAbbr, () -> checkCompletion(processedCount, totalTrainers));
                                } else if ("Session".equals(currentReportType) && isSessionCoach) {
                                    fetchTrainerAttendance(trainer, monthAbbr, () -> checkCompletion(processedCount, totalTrainers));
                                } else {
                                    // Skip this trainer for current view
                                    checkCompletion(processedCount, totalTrainers);
                                }
                            } else {
                                checkCompletion(processedCount, totalTrainers);
                            }
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        progressDialog.dismiss();
                        Toast.makeText(CoachPayoutReportActivity.this, "Failed to load trainers", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void checkCompletion(AtomicInteger processedCount, long total) {
        if (processedCount.incrementAndGet() >= total) {
            progressDialog.dismiss();
        }
    }

    private void processMonthlyCoach(Trainer trainer, String monthAbbr, Runnable onComplete) {
        CoachPayoutReportModel reportModel = new CoachPayoutReportModel(trainer.getName(), trainer.getPhone());
        reportModel.setRateType("Monthly");
        reportModel.setMonthlyRate(trainer.getMonthlyAmount());
        
        // For monthly coaches, total earned is just the fixed monthly amount
        // We still fetch status and paid amount
        fetchPayoutStatus(reportModel, monthAbbr, onComplete);
    }

    // Updated signature to accept callback
    private void fetchTrainerAttendance(Trainer trainer, String monthAbbr, Runnable onComplete) {
        CoachPayoutReportModel reportModel = new CoachPayoutReportModel(trainer.getName(), trainer.getPhone());
        reportModel.setRateType("Session");
        
        // Handle Per Day vs Session rates internally in model or here
        if ("Per Day".equalsIgnoreCase(trainer.getRateType())) {
            reportModel.setRateType("Per Day");
            reportModel.setPerDayRate(trainer.getPerDayAmount());
        }
        
        reportModel.setBaseRate(trainer.getBaseAmount());
        reportModel.setFullDayRate(trainer.getFullDayAmount());
        reportModel.setHalfDayRate(trainer.getHalfDayAmount());

        sessionsRef.child(trainer.getPhone())
                .child(selectedYear)
                .child(monthAbbr)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        int totalSessions = 0;
                        for (DataSnapshot daySnap : snapshot.getChildren()) {
                            totalSessions += (int) daySnap.getChildrenCount();
                        }
                        reportModel.setRegularSessions(totalSessions);
                        reportModel.setSession(String.valueOf(totalSessions));
                        fetchExtraMatches(reportModel, monthAbbr, onComplete);
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                         onComplete.run();
                    }
                });
    }

    private void fetchExtraMatches(CoachPayoutReportModel reportModel, String monthAbbr, Runnable onComplete) {
        attendanceRef.child(reportModel.getTrainerPhone())
                .child(selectedYear)
                .child(monthAbbr)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        int fullDay = 0, halfDay = 0, fullUmpire = 0, halfUmpire = 0;

                        if (snapshot.hasChild("manual_counts")) {
                            DataSnapshot counts = snapshot.child("manual_counts");
                            halfDay = counts.child("halfCoach").exists() ? counts.child("halfCoach").getValue(Integer.class) : 0;
                            fullDay = counts.child("fullCoach").exists() ? counts.child("fullCoach").getValue(Integer.class) : 0;
                            halfUmpire = counts.child("halfUmpire").exists() ? counts.child("halfUmpire").getValue(Integer.class) : 0;
                            fullUmpire = counts.child("fullUmpire").exists() ? counts.child("fullUmpire").getValue(Integer.class) : 0;
                        } else {
                            for (DataSnapshot daySnap : snapshot.getChildren()) {
                                if (daySnap.hasChildren()) {
                                    for (DataSnapshot matchSnap : daySnap.getChildren()) {
                                        String status = matchSnap.getValue(String.class);
                                        if (status != null) {
                                            switch (status) {
                                                case "Full Day Coach": fullDay++; break;
                                                case "Half Day Coach": halfDay++; break;
                                                case "Full Day Umpire": fullUmpire++; break;
                                                case "Half Day Umpire": halfUmpire++; break;
                                            }
                                        }
                                    }
                                } else {
                                    String status = daySnap.getValue(String.class);
                                    if (status != null) {
                                        switch (status) {
                                            case "Full Day Coach": fullDay++; break;
                                            case "Half Day Coach": halfDay++; break;
                                            case "Full Day Umpire": fullUmpire++; break;
                                            case "Half Day Umpire": halfUmpire++; break;
                                        }
                                    }
                                }
                            }
                        }

                        reportModel.setFullDayCoachCount(fullDay);
                        reportModel.setHalfDayCoachCount(halfDay);
                        reportModel.setFullDayUmpireCount(fullUmpire);
                        reportModel.setHalfDayUmpireCount(halfUmpire);

                        fetchPayoutStatus(reportModel, monthAbbr, onComplete);
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        onComplete.run();
                    }
                });
    }
    private synchronized void updateReportList(CoachPayoutReportModel reportModel) {
        runOnUiThread(() -> {
            boolean exists = false;
            for(int i=0; i<reportList.size(); i++) {
                if(reportList.get(i).getTrainerPhone().equals(reportModel.getTrainerPhone())) {
                    reportList.set(i, reportModel);
                    exists = true;
                    break;
                }
            }
            if(!exists) {
                reportList.add(reportModel);
            }
            adapter.notifyDataSetChanged();
            calculateTotalPayout();
        });
    }
    private void calculateTotalPayout() {
        double totalPayout = 0;
        for (CoachPayoutReportModel model : reportList) {
            totalPayout += model.getTotalEarned();
        }
        tvTotalAcademyPayout.setText("₹" + (int) totalPayout);
    }
    private void savePayoutStatus(CoachPayoutReportModel model, String status) {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Confirm Status Update")
                .setMessage("Are you sure you want to mark " + model.getTrainerName() + " as " + status + "?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    DatabaseReference statusRef = FirebaseDatabase.getInstance().getReference("CoachPayoutStatus")
                            .child(academyId)
                            .child(selectedYear)
                            .child(selectedMonthAbbr)
                            .child(model.getTrainerPhone());
                    statusRef.setValue(status).addOnSuccessListener(aVoid -> {
                        model.setStatus(status);
                        if ("Paid".equalsIgnoreCase(status)) {
                            addPayoutToExpenses(model);
                        }
                        Toast.makeText(this, "Status updated to " + status, Toast.LENGTH_SHORT).show();
                        adapter.notifyDataSetChanged(); // Refresh badge
                    });
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void addPayoutToExpenses(CoachPayoutReportModel model) {
        // Generate Unique ID string: TrainerName_Month_Year (e.g., "JohnDoe_January_2025")
        // Sanitizing name to remove special chars for key safety
        String safeName = model.getTrainerName().replaceAll("[^a-zA-Z0-9]", "_");
        String expenseId = safeName + "_" + selectedMonthFull + "_" + selectedYear;
        
        java.util.Map<String, Object> expenseData = new java.util.HashMap<>();
        expenseData.put("id", expenseId);
        expenseData.put("academyId", academyId);
        expenseData.put("amount", String.valueOf((int)model.getTotalEarned()));
        expenseData.put("category", "Staff Salary");
        expenseData.put("date", new SimpleDateFormat("dd/MM/yyyy", Locale.US).format(new Date()));
        expenseData.put("description", "Coach Payout for " + selectedMonthFull);
        // Expense Month usually tracks when the money went out (Cashflow), so we use Current Month
        expenseData.put("month", new SimpleDateFormat("yyyy-MM", Locale.US).format(new Date()));
        expenseData.put("status", "Paid");
        expenseData.put("timestamp", ServerValue.TIMESTAMP);
        expenseData.put("title", model.getTrainerName());

        expensesRef.child(expenseId).setValue(expenseData);
    }

    private void fetchPayoutStatus(CoachPayoutReportModel reportModel, String monthAbbr, Runnable onComplete) {
        FirebaseDatabase.getInstance().getReference("CoachPayoutStatus")
                .child(academyId)
                .child(selectedYear)
                .child(monthAbbr)
                .child(reportModel.getTrainerPhone())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            reportModel.setStatus(snapshot.getValue(String.class));
                        }
                        fetchPaidAmount(reportModel, monthAbbr, onComplete);
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        fetchPaidAmount(reportModel, monthAbbr, onComplete);
                    }
                });
    }

    private void fetchPaidAmount(CoachPayoutReportModel reportModel, String monthAbbr, Runnable onComplete) {
        // Use the same standardized key logic: TrainerName_Month_Year
        String safeName = reportModel.getTrainerName().replaceAll("[^a-zA-Z0-9]", "_");
        String expenseId = safeName + "_" + selectedMonthFull + "_" + selectedYear;

        expensesRef.child(expenseId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                double totalPaid = 0;
                if (snapshot.exists()) {
                    String amountStr = snapshot.child("amount").getValue(String.class);
                    if (amountStr != null) {
                        try {
                            String cleanAmount = amountStr.replace("₹", "").trim();
                            totalPaid = Double.parseDouble(cleanAmount);
                        } catch (Exception e) {
                            Log.e(TAG, "Error parsing amount: " + amountStr);
                        }
                    }
                }
                reportModel.setPaidAmount(totalPaid);
                updateReportList(reportModel);
                onComplete.run();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                onComplete.run();
            }
        });
    }
    public void createPdfReport() {
        if (reportList.isEmpty()) {
            Toast.makeText(this, "No data to export", Toast.LENGTH_SHORT).show();
            return;
        }
        int pgwidth = 1600; // Increased width to prevent overlapping
        int rowHeight = 40;
        int tableHeaderHeight = 45;
        int pgheight = 325 + (reportList.size() * rowHeight) + 150;
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pgwidth, pgheight, 1).create();
        PdfDocument.Page page1 = document.startPage(pageInfo);
        Canvas canvas = page1.getCanvas();
        Paint fillPaint = new Paint();
        Paint linePaint = new Paint();
        Paint headerLinePaint = new Paint();
        Paint titlePaint = new Paint();
        Paint headerPaint = new Paint();
        Paint textPaint = new Paint();
        // 1. Set Solid White Background
        canvas.drawColor(Color.WHITE);
        // 2. Corporate Header Section
        fillPaint.setColor(Color.rgb(33, 37, 41)); // Dark Charcoal
        canvas.drawRect(0, 0, pgwidth, 120, fillPaint);
        titlePaint.setColor(Color.WHITE);
        titlePaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        titlePaint.setTextSize(36);
        canvas.drawText("SUMEET SPORTS ACADEMY", 40, 70, titlePaint);
        titlePaint.setTextSize(20);
        titlePaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL));
        titlePaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("PAYOUT STATEMENT", pgwidth - 40, 70, titlePaint);
        // 3. Statement Info & Summary Box
        textPaint.setColor(Color.BLACK);
        textPaint.setTextSize(12);
        textPaint.setTextAlign(Paint.Align.LEFT);
        textPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));

        canvas.drawText("STATEMENT FOR:", 40, 160, textPaint);
        textPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL));
        canvas.drawText(selectedMonthFull.toUpperCase() + " " + selectedYear, 40, 180, textPaint);

        canvas.drawText("GENERATED ON:", 40, 210, textPaint);
        canvas.drawText(new SimpleDateFormat("dd MMM yyyy", Locale.US).format(new Date()), 40, 230, textPaint);
        // Summary Card (Top Right)
        float summaryBoxWidth = 250;
        float summaryBoxX = pgwidth - summaryBoxWidth - 40;
        fillPaint.setColor(Color.rgb(248, 249, 250));
        canvas.drawRoundRect(summaryBoxX, 140, pgwidth - 40, 240, 10, 10, fillPaint);
        fillPaint.setStyle(Paint.Style.STROKE);
        fillPaint.setColor(Color.rgb(222, 226, 230));
        canvas.drawRoundRect(summaryBoxX, 140, pgwidth - 40, 240, 10, 10, fillPaint);
        fillPaint.setStyle(Paint.Style.FILL);
        double grandDue = 0;

        for (CoachPayoutReportModel m : reportList) {
             double due = m.getTotalEarned() - m.getPaidAmount();
             if (due < 0) due = 0; // Prevent negative due
             grandDue += due;
        }
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setColor(Color.rgb(108, 117, 125));
        canvas.drawText("TOTAL DUE", summaryBoxX + summaryBoxWidth/2, 170, textPaint);
        textPaint.setColor(Color.rgb(26, 115, 232));
        textPaint.setTextSize(24);
        textPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        canvas.drawText("₹" + (int)grandDue, summaryBoxX + summaryBoxWidth/2, 210, textPaint);
        // 4. Minimalist Table Header
        float tableTop = 280;
        headerPaint.setColor(Color.rgb(33, 37, 41));
        canvas.drawRect(20, tableTop, pgwidth - 20, tableTop + tableHeaderHeight, headerPaint);
        headerPaint.setColor(Color.WHITE);
        headerPaint.setTextSize(10);
        headerPaint.setTextAlign(Paint.Align.CENTER);
        headerPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));

        // Expanded coordinates for 1600 width - 14 columns
        float[] xCoords = {20, 220, 310, 380, 480, 560, 640, 740, 820, 900, 1000, 1120, 1230, 1340, 1580};
        String[] headers = {"COACH NAME", "BASE RATE", "SESS", "BASE TOT", "HALF CNT", "HALF RATE", "HALF TOT", "FULL CNT", "FULL RATE", "FULL TOT", "TOTAL", "PAID", "BALANCE", "STATUS"};
        for (int i = 0; i < headers.length; i++) {
            float centerX = (xCoords[i] + xCoords[i+1]) / 2;
            canvas.drawText(headers[i], centerX, tableTop + 28, headerPaint);
        }
        // Setup lines
        linePaint.setColor(Color.rgb(233, 236, 239));
        headerLinePaint.setColor(Color.WHITE);
        float dataTop = tableTop + tableHeaderHeight;
        float tableBottom = dataTop + (reportList.size() * rowHeight);
        // Draw vertical lines
        for (float x : xCoords) {
            canvas.drawLine(x, tableTop, x, tableTop + tableHeaderHeight, headerLinePaint);
            canvas.drawLine(x, tableTop + tableHeaderHeight, x, tableBottom, linePaint);
        }
        // Draw horizontal lines
        canvas.drawLine(20, tableTop + tableHeaderHeight, pgwidth - 20, tableTop + tableHeaderHeight, linePaint);
        for (int i = 1; i < reportList.size(); i++) {
            float hy = dataTop + i * rowHeight;
            canvas.drawLine(20, hy, pgwidth - 20, hy, linePaint);
        }
        canvas.drawLine(20, tableBottom, pgwidth - 20, tableBottom, linePaint);
        // 5. Data Rows with Alternate Backgrounds and Separators
        textPaint.setTextSize(10);
        textPaint.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < reportList.size(); i++) {
            CoachPayoutReportModel model = reportList.get(i);
            float rowTop = dataTop + i * rowHeight;
            if (i % 2 == 0) {
                fillPaint.setColor(Color.rgb(248, 249, 250));
                canvas.drawRect(20, rowTop, pgwidth - 20, rowTop + rowHeight, fillPaint);
            }
            float textY = rowTop + 25;
            textPaint.setColor(Color.rgb(33, 37, 41));
            textPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL));
            // Coach Name - Left Align
            textPaint.setTextAlign(Paint.Align.LEFT);
            canvas.drawText(model.getTrainerName(), xCoords[0] + 10, textY, textPaint);
            // Numbers - Right Align
            textPaint.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText("₹" + (int)model.getBaseRate(), xCoords[2] - 10, textY, textPaint);
            canvas.drawText(String.valueOf(model.getRegularSessions()), xCoords[3] - 10, textY, textPaint);
            canvas.drawText("₹" + (int)model.getBaseTotalAmt(), xCoords[4] - 10, textY, textPaint);
            canvas.drawText(String.valueOf(model.getHalfTotalCount()), xCoords[5] - 10, textY, textPaint);
            canvas.drawText("₹" + (int)model.getHalfDayRate(), xCoords[6] - 10, textY, textPaint);
            canvas.drawText("₹" + (int)model.getHalfTotalAmt(), xCoords[7] - 10, textY, textPaint);
            canvas.drawText(String.valueOf(model.getFullTotalCount()), xCoords[8] - 10, textY, textPaint);
            canvas.drawText("₹" + (int)model.getFullDayRate(), xCoords[9] - 10, textY, textPaint);
            canvas.drawText("₹" + (int)model.getFullTotalAmt(), xCoords[10] - 10, textY, textPaint);
            // Total - Bold Blue

            textPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            textPaint.setColor(Color.rgb(26, 115, 232));
            canvas.drawText("₹" + (int)model.getTotalEarned(), xCoords[11] - 10, textY, textPaint);
            // Paid and Balance - Normal Black
            textPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL));
            textPaint.setColor(Color.rgb(33, 37, 41));
            textPaint.setColor(Color.rgb(33, 37, 41));
            canvas.drawText("₹" + (int)model.getPaidAmount(), xCoords[12] - 10, textY, textPaint);

            double balance = model.getTotalEarned() - model.getPaidAmount();
            if (balance < 0) balance = 0; // Fix negative balance display in report

            canvas.drawText("₹" + (int)balance, xCoords[13] - 10, textY, textPaint);
            // Status - Center, Bold, Colored
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            if ("Paid".equalsIgnoreCase(model.getStatus())) {
                textPaint.setColor(Color.rgb(40, 167, 69)); // Success Green
            } else {
                textPaint.setColor(Color.rgb(220, 53, 69)); // Danger Red
            }
            canvas.drawText(model.getStatus() != null ? model.getStatus().toUpperCase() : "UNPAID", (xCoords[13] + xCoords[14]) / 2, textY, textPaint);
        }
        // 6. Footer & Signature Section
        float footerY = pgheight - 150;
        linePaint.setColor(Color.BLACK);
        canvas.drawLine(pgwidth - 250, footerY, pgwidth - 40, footerY, linePaint);

        textPaint.setColor(Color.BLACK);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        canvas.drawText("AUTHORIZED SIGNATORY", pgwidth - 145, footerY + 20, textPaint);
        textPaint.setColor(Color.GRAY);
        textPaint.setTextAlign(Paint.Align.LEFT);
        textPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL));
        textPaint.setTextSize(9);
        canvas.drawText("This is an official payout statement generated by Sports Academy Management System.", 40, pgheight - 40, textPaint);
        canvas.drawText("For any discrepancies, please contact the administration office.", 40, pgheight - 25, textPaint);
        document.finishPage(page1);
        String fileName = "Payout_Report_" + selectedMonthAbbr + "_" + System.currentTimeMillis() + ".pdf";
        File filePath = new File(getExternalFilesDir(null), fileName);
        try {
            document.writeTo(new FileOutputStream(filePath));
            Toast.makeText(this, "PDF Exported Successfully", Toast.LENGTH_LONG).show();
            openPdf(filePath);
        } catch (IOException e) {
            Log.e(TAG, "Error writing PDF", e);
            Toast.makeText(this, "Export Failed", Toast.LENGTH_SHORT).show();
        } finally {
            document.close();
        }
    }
    private void openPdf(File file) {
        Uri path = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(path, "application/pdf");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "No PDF viewer found", Toast.LENGTH_SHORT).show();
        }
    }
}
package com.spark.sportsacademy;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.spark.sportsacademy.Adapter.ExpensesAdapter;
import com.spark.sportsacademy.Model.ExpensesModel;

import java.util.ArrayList;
import java.util.List;

public class CoachExpensesActivity extends AppCompatActivity {

    private Button btnAdd, btnSave;
    private RecyclerView expensesRecyclerView;
    private ExpensesAdapter expensesAdapter;
    private List<ExpensesModel> expensesList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_coach_expenses);

        // Initialize Views
        btnAdd = findViewById(R.id.btn_add);
        btnSave = findViewById(R.id.btn_save);
        expensesRecyclerView = findViewById(R.id.trainer_recycler_view);

        // Setup RecyclerView with dummy data
        expensesList = new ArrayList<>();
        expensesList.add(new ExpensesModel("John Doe", "₹2000", "3", "4"));
        expensesList.add(new ExpensesModel("Rohit Sharma", "₹1500", "2", "5"));
        expensesList.add(new ExpensesModel("Aman Gupta", "₹1800", "4", "4"));

        expensesAdapter = new ExpensesAdapter(expensesList);
        expensesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        expensesRecyclerView.setAdapter(expensesAdapter);

        // + Add button → Go to AddCoachActivity
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CoachExpensesActivity.this, CoachEAddActivity.class);
                startActivity(intent);
            }
        });

        // Save button → perform save action
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveExpenses();
            }
        });
    }

    // Method to save expenses
    private void saveExpenses() {
        // Example: just print/log the data for now
        for (ExpensesModel expense : expensesList) {
            System.out.println("Saving: " + expense.getName() + ", "
                    + expense.getBaseAmount() + ", "
                    + expense.getSession() + ", "
                    + expense.getHalfDayCoach());
        }

        // Show a confirmation message
        Toast.makeText(this, "Expenses saved successfully!", Toast.LENGTH_SHORT).show();
    }
}

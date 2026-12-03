package com.spark.sportsacademy.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.spark.sportsacademy.Model.ExpensesModel;
import com.spark.sportsacademy.R;

import java.util.List;

public class ExpensesAdapter extends RecyclerView.Adapter<ExpensesAdapter.ExpensesViewHolder> {

    private List<ExpensesModel> expensesList;

    public ExpensesAdapter(List<ExpensesModel> expensesList) {
        this.expensesList = expensesList;
    }

    @NonNull
    @Override
    public ExpensesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_coachexpenses, parent, false);
        return new ExpensesViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpensesViewHolder holder, int position) {
        ExpensesModel expense = expensesList.get(position);
        holder.name.setText(expense.getName());
        holder.baseAmount.setText(expense.getBaseAmount());
        holder.session.setText(expense.getSession());
        holder.halfDay.setText(expense.getHalfDayCoach());
    }

    @Override
    public int getItemCount() {
        return expensesList.size();
    }

    static class ExpensesViewHolder extends RecyclerView.ViewHolder {
        TextView name, baseAmount, session, halfDay;

        public ExpensesViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.text_trainer_name);
            baseAmount = itemView.findViewById(R.id.text_base_amount);
            session = itemView.findViewById(R.id.text_session);
            halfDay = itemView.findViewById(R.id.text_half_day);
        }
    }
}

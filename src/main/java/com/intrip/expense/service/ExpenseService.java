package com.intrip.expense.service;

import com.intrip.expense.dto.CreateExpenseRequest;
import com.intrip.expense.entity.Expense;

public interface ExpenseService {
    public Expense createExpense(Long tripId, Long paidByUserId, CreateExpenseRequest request);
}

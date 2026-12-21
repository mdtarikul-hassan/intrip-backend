package com.intrip.expense.repo;

import com.intrip.expense.entity.Expense;
import com.intrip.trip.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExpenseRepo extends JpaRepository<Expense, Long> {
    List<Expense> findByTripIdOrderByExpenseDateDesc(Long tripId);
    Optional<Expense> findByIdAndTripId(Long id, Long tripId);
    List<Expense> findByPaidByIdAndTripId(Long userId, Long tripId);

}

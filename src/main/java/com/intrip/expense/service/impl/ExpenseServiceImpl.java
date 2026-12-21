package com.intrip.expense.service.impl;

import com.intrip.expense.dto.CreateExpenseRequest;
import com.intrip.expense.dto.ExpenseSplitRequest;
import com.intrip.expense.entity.Expense;
import com.intrip.expense.entity.ExpenseSplit;
import com.intrip.expense.repo.ExpenseRepo;
import com.intrip.expense.repo.ExpenseSplitRepo;
import com.intrip.expense.service.ExpenseService;
import com.intrip.trip.entity.Trip;
import com.intrip.trip.repo.TripMemberRepo;
import com.intrip.trip.repo.TripRepo;
import com.intrip.user.entity.User;
import com.intrip.user.repo.UserRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepo expenseRepo;
    private final ExpenseSplitRepo splitRepo;
    private final TripRepo tripRepo;
    private final TripMemberRepo tripMemberRepo;
    private  final UserRepo userRepo;

    @Transactional
    @Override
    public Expense createExpense(Long tripId, Long paidByUserId, CreateExpenseRequest request) {
        Trip trip = tripRepo.findById(tripId)
                .orElseThrow(()-> new IllegalArgumentException("Trip not found"));
        if (!tripMemberRepo.existsByTrip_IdAndUser_Id(tripId,paidByUserId)){
            throw new IllegalArgumentException("Payment user is not a trip member");
        }
        BigDecimal splitTotal = BigDecimal.ZERO;
        Set<Long> userIds = new HashSet<>();
        for (ExpenseSplitRequest split: request.splits()){
            if (split.shareAmount().signum()<0){
                throw new IllegalArgumentException("Split amount cannot be negative");
            }
            if (!userIds.add(split.userId())){
                throw new IllegalArgumentException("Duplicate user in expense splits");
            }
            if (!tripMemberRepo.existsByTrip_IdAndUser_Id(tripId,split.userId())){
                throw new IllegalArgumentException("Split user is not a trip member");
            }
            splitTotal = splitTotal.add(split.shareAmount());
        }
        if (splitTotal.compareTo(request.amount())!=0){
            throw new IllegalArgumentException("Split total must equal expense amount");
        }
        User paidBy = userRepo.findById(paidByUserId)
                .orElseThrow(()->
                        new IllegalArgumentException("User not found"));

        Expense expense = new Expense();
        expense.setTrip(trip);
        expense.setPaidBy(paidBy);
        expense.setTitle(request.title());
        expense.setDescription(request.description());
        expense.setExpenseCategory(request.category());
        expense.setAmount(request.amount());
        expense.setExpenseDate(request.expenseDate());
        Expense savedExpense = expenseRepo.save(expense);
        for (ExpenseSplitRequest split: request.splits()){
            User splitUser = userRepo.findById(split.userId())
                    .orElseThrow(()-> new IllegalArgumentException("User not found"));
            ExpenseSplit expenseSplit = new ExpenseSplit();
            expenseSplit.setExpense(savedExpense);
            expenseSplit.setUser(splitUser);
            expenseSplit.setShareAmount(split.shareAmount());
            splitRepo.save(expenseSplit);
        }
        return savedExpense;
    }
}

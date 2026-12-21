package com.intrip.expense.service.impl;

import com.intrip.expense.dto.MemberBalanceResponse;
import com.intrip.expense.entity.Expense;
import com.intrip.expense.entity.ExpenseSplit;
import com.intrip.expense.repo.ExpenseRepo;
import com.intrip.expense.repo.ExpenseSplitRepo;
import com.intrip.expense.service.BalanceService;
import com.intrip.settlement.entity.Settlement;
import com.intrip.settlement.repo.SettlementRepo;
import com.intrip.trip.entity.TripMember;
import com.intrip.trip.repo.TripMemberRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BalanceServiceImpl implements BalanceService {

    private final TripMemberRepo tripMemberRepo;
    private final ExpenseRepo expenseRepo;
    private final ExpenseSplitRepo splitRepo;
    private final SettlementRepo settlementRepo;

    @Override
    public List<MemberBalanceResponse> getBalances(Long tripId) {
        List<TripMember> members = tripMemberRepo.findByTrip_Id(tripId);
        List<Expense> expenses = expenseRepo.findByTripIdOrderByExpenseDateDesc(tripId);
        List<Settlement> settlements = settlementRepo.findByTripIdOrderBySettledAtDesc(tripId);
        List<MemberBalanceResponse> results = new ArrayList<>();
        for (TripMember member:members){
            Long userId = member.getUser().getId();
            BigDecimal totalPaid = expenses.stream()
                    .filter(e->e.getPaidBy().getId().equals(userId))
                    .map(Expense::getAmount)
                    .reduce(BigDecimal.ZERO,BigDecimal::add);
            List<ExpenseSplit> splits = splitRepo.findByExpenseTripIdAndUserId(tripId,userId);

            BigDecimal totalShare = splits.stream()
                    .map(ExpenseSplit::getShareAmount)
                    .reduce(BigDecimal.ZERO,BigDecimal::add);

            BigDecimal settlementsSent = settlements.stream()
                    .filter(s-> s.getPayer().getId().equals(userId))
                    .map(Settlement::getAmount)
                    .reduce(BigDecimal.ZERO,BigDecimal::add);

            BigDecimal settlementReceived = settlements.stream()
                    .filter(s-> s.getPayee().getId().equals(userId))
                    .map(Settlement::getAmount)
                    .reduce(BigDecimal.ZERO,BigDecimal::add);
            //Net Balance = Paid Amount - Share Amount + Settlements Sent - Settlements Received
            BigDecimal netBalance = totalPaid
                    .subtract(totalShare)
                    .add(settlementsSent)
                    .subtract(settlementReceived);
            results.add(new MemberBalanceResponse(
                    userId,
                    member.getUser().getFullName(),
                    totalPaid,
                    totalShare,
                    settlementsSent,
                    settlementReceived,
                    netBalance
            ));
        }
        return results;
    }
}

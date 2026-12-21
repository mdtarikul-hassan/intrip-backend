package com.intrip.expense.controller;

import com.intrip.expense.dto.CreateExpenseRequest;
import com.intrip.expense.dto.MemberBalanceResponse;
import com.intrip.expense.service.BalanceService;
import com.intrip.expense.service.ExpenseService;
import com.intrip.settlement.service.SettlementService;
import com.intrip.trip.repo.TripMemberRepo;
import com.intrip.user.entity.User;
import com.intrip.user.repo.UserRepo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/trpis/{tripId}")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final SettlementService settlementService;
    private final BalanceService balanceService;
    private final UserRepo userRepo;
    private final TripMemberRepo tripMemberRepo;

    @PostMapping("/expenses")
    public ResponseEntity<Void> createExpense(
            @PathVariable Long tripId,
            @Valid @RequestBody CreateExpenseRequest request,
            Authentication authentication
    ){
        User currentUser = getCurrentUser(authentication);
        expenseService.createExpense(tripId, currentUser.getId(),request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/balances")
    public ResponseEntity<List<MemberBalanceResponse>> getBalances(
            @PathVariable Long tripId,
            Authentication authentication
    ){
        User currentUser = getCurrentUser(authentication);
        if (!tripMemberRepo.existsByTrip_IdAndUser_Id(tripId,currentUser.getId())){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(balanceService.getBalances(tripId));
    }

    private User getCurrentUser(Authentication authentication) {
        return userRepo.findByEmail(authentication.getName()).orElseThrow(
                () -> new IllegalArgumentException("Authenticated User not found")
        );
    }


}

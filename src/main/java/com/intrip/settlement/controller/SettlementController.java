package com.intrip.settlement.controller;

import com.intrip.settlement.dto.CreateSettlementRequest;
import com.intrip.settlement.service.SettlementService;
import com.intrip.user.entity.User;
import com.intrip.user.repo.UserRepo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/trips/{tripId}/setttlements")
public class SettlementController {

    private final UserRepo userRepo;
    private final SettlementService settlementService;

    @PostMapping("/settlements")
    public ResponseEntity<Void> createSettlement(
            @PathVariable Long tripId,
            @Valid @RequestBody CreateSettlementRequest request,
            Authentication authentication
    ){
        User currentUser = userRepo.findByEmail(authentication.getName())
                .orElseThrow(()->
                        new IllegalArgumentException("Authenticated user not found"));
        settlementService.createSettlement(tripId, currentUser.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

}

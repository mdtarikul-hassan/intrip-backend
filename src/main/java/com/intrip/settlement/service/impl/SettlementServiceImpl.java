package com.intrip.settlement.service.impl;

import com.intrip.settlement.dto.CreateSettlementRequest;
import com.intrip.settlement.entity.Settlement;
import com.intrip.settlement.repo.SettlementRepo;
import com.intrip.settlement.service.SettlementService;
import com.intrip.trip.entity.Trip;
import com.intrip.trip.repo.TripMemberRepo;
import com.intrip.trip.repo.TripRepo;
import com.intrip.user.entity.User;
import com.intrip.user.repo.UserRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SettlementServiceImpl implements SettlementService {

    private final SettlementRepo settlementRepo;
    private final TripRepo tripRepo;
    private final TripMemberRepo tripMemberRepo;
    private final UserRepo userRepo;

    @Transactional
    @Override
    public Settlement createSettlement(Long tripId, Long payerId, CreateSettlementRequest request) {
        if (payerId.equals(request.payeeId())){
            throw new IllegalArgumentException("Payer and payee cannot be same user");
        }
        Trip trip = tripRepo.findById(tripId)
                .orElseThrow(()->
                        new IllegalArgumentException("Trip not found"));

        if (!tripMemberRepo.existsByTrip_IdAndUser_Id(tripId,payerId)){
            throw new IllegalArgumentException("Payer is not a member of this trip");
        }
        if (!tripMemberRepo.existsByTrip_IdAndUser_Id(tripId,request.payeeId())){
            throw new IllegalArgumentException("Payee is not a member of this trip");
        }
        User payer = userRepo.findById(payerId)
                .orElseThrow(()->
                        new IllegalArgumentException("Payer not found"));
        User payee = userRepo.findById(request.payeeId())
                .orElseThrow(()->
                        new IllegalArgumentException("Payee not found"));

        Settlement settlement = new Settlement();
        settlement.setTrip(trip);
        settlement.setPayer(payer);
        settlement.setPayee(payee);
        settlement.setAmount(request.amount());
        settlement.setNote(request.note());
        settlement.setSettledAt(LocalDateTime.now());
        return settlementRepo.save(settlement);
    }
}

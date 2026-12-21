package com.intrip.settlement.repo;

import com.intrip.settlement.entity.Settlement;
import com.intrip.trip.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SettlementRepo extends JpaRepository<Settlement, Long> {
    List<Settlement> findByTripId(Long tripId);
    List<Settlement> findByTripIdOrderBySettledAtDesc(Long tripId);
    List<Settlement> findByTripIdAndPayeeId(Long tripId, Long payeeId);
    List<Settlement> findByTripIdAndPayerId(Long tripId, Long payerId);
}

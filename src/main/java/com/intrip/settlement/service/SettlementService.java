package com.intrip.settlement.service;

import com.intrip.settlement.dto.CreateSettlementRequest;
import com.intrip.settlement.entity.Settlement;

public interface SettlementService {

    public Settlement createSettlement(Long tripId, Long payerId, CreateSettlementRequest settlement);
}

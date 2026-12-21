package com.intrip.expense.service;

import com.intrip.expense.dto.MemberBalanceResponse;

import java.util.List;

public interface BalanceService {
    public List<MemberBalanceResponse> getBalances(Long tripId);
}

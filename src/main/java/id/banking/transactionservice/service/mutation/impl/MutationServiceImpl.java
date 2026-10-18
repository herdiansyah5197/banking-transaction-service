package id.banking.transactionservice.service.mutation.impl;

import id.banking.transactionservice.dto.*;
import id.banking.transactionservice.service.coreintegration.TransactionCoreService;
import id.banking.transactionservice.service.mutation.MutationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Service
@Slf4j
public class MutationServiceImpl implements MutationService {

    private final TransactionCoreService transactionCoreService;

    public MutationServiceImpl(TransactionCoreService transactionCoreService) {
        this.transactionCoreService = transactionCoreService;
    }

    @Override
    public PagingBaseResponse<TransactionHistoryDto> lastHistoryTransactions(LastTransactionHistoryRequest request) {
        return transactionCoreService.lastHistory(request);
    }

    @Override
    public PagingBaseResponse<TransactionHistoryDto> filterHistoryTransactions(TransactionHistoryFilterRequest request) {
        return transactionCoreService.filterHistory(request);
    }
}

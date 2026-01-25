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
        try {
            return transactionCoreService.lastHistory(request);
        }catch (Exception e){
            log.error(e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public PagingBaseResponse<TransactionHistoryDto> filterHistoryTransactions(TransactionHistoryFilterRequest request) {
        try {
            return transactionCoreService.filterHistory(request);
        }catch (Exception e){
            log.error(e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }
}

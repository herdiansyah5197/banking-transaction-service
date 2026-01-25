package id.banking.transactionservice.service.transfer.impl;

import id.banking.transactionservice.dto.TransferRequest;
import id.banking.transactionservice.dto.TransferResponse;
import id.banking.transactionservice.service.coreintegration.TransactionCoreService;
import id.banking.transactionservice.service.transfer.TransferService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Service
@Slf4j
public class TransferServiceImpl implements TransferService {

    private final TransactionCoreService transactionCoreService;

    public TransferServiceImpl(TransactionCoreService transactionCoreService) {
        this.transactionCoreService = transactionCoreService;
    }

    @Override
    public TransferResponse transferOnUs(TransferRequest transferRequest) {
        try {
            return transactionCoreService.transferOnUs(transferRequest);
        }catch (Exception e){
            log.error(e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }
}

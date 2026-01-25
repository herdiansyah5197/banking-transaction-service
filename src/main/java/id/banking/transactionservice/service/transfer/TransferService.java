package id.banking.transactionservice.service.transfer;


import id.banking.transactionservice.dto.TransferRequest;
import id.banking.transactionservice.dto.TransferResponse;

public interface TransferService {
    TransferResponse transferOnUs(TransferRequest transferRequest);
}

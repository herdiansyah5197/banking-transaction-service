package id.banking.transactionservice.service.mutation;

import id.banking.transactionservice.dto.LastTransactionHistoryRequest;
import id.banking.transactionservice.dto.PagingBaseResponse;
import id.banking.transactionservice.dto.TransactionHistoryDto;
import id.banking.transactionservice.dto.TransactionHistoryFilterRequest;

public interface MutationService {

    PagingBaseResponse<TransactionHistoryDto> lastHistoryTransactions(LastTransactionHistoryRequest transferRequest);
    PagingBaseResponse<TransactionHistoryDto> filterHistoryTransactions(TransactionHistoryFilterRequest transferRequest);
}

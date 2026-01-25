package id.banking.transactionservice.service.coreintegration;


import id.banking.transactionservice.dto.*;
import id.banking.transactionservice.service.coreintegration.feign.TransactionFeignClient;
import org.springframework.stereotype.Service;

@Service
public class TransactionCoreService {

    private final TransactionFeignClient transactionFeignClient;

    public TransactionCoreService(TransactionFeignClient transactionFeignClient) {
        this.transactionFeignClient = transactionFeignClient;
    }

    public TransferResponse transferOnUs(TransferRequest transferRequest) {
        return transactionFeignClient.transferExecute(transferRequest).getBody();
    }

    public PagingBaseResponse<TransactionHistoryDto> lastHistory(LastTransactionHistoryRequest request)  {
        return transactionFeignClient.lastHistory(request).getBody();
    }

    public PagingBaseResponse<TransactionHistoryDto> filterHistory(TransactionHistoryFilterRequest request)  {
        return transactionFeignClient.filterHistory(request).getBody();
    }
}


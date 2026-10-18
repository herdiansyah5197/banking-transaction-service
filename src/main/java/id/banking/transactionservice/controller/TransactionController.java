package id.banking.transactionservice.controller;

import id.banking.transactionservice.dto.*;
import id.banking.transactionservice.service.mutation.MutationService;
import id.banking.transactionservice.service.transfer.TransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/transaction")
@RequiredArgsConstructor
public class TransactionController {


    private final TransferService transferService;
    private final MutationService mutationService;


    @PostMapping("/transfer-execute")
    public TransferResponse detailCustomer(@RequestBody @Valid TransferRequest request)  {
        return transferService.transferOnUs(request);
    }

    @PostMapping("/last-mutation")
    public PagingBaseResponse<TransactionHistoryDto> lastHistory(@RequestBody @Valid LastTransactionHistoryRequest request)  {
        return mutationService.lastHistoryTransactions(request);
    }

    @PostMapping("/filter-mutation")
    public PagingBaseResponse<TransactionHistoryDto> filterHistory(@RequestBody @Valid TransactionHistoryFilterRequest request)  {
        return mutationService.filterHistoryTransactions(request);
    }
}

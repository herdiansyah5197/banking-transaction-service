package id.banking.transactionservice.service.coreintegration.feign;

import id.banking.transactionservice.dto.*;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "transactionFeignClient",
        url = "${url.core}"
)
public interface TransactionFeignClient {

    @PostMapping(
            value = "/transaction/transfer-on-us",
            consumes = "application/json",
            produces = "application/json"
    )
    ResponseEntity<TransferResponse> transferExecute(
            @RequestBody @Valid TransferRequest request
    );

    @PostMapping(
            value = "/transaction/last-history",
            consumes = "application/json",
            produces = "application/json"
    )
    ResponseEntity<PagingBaseResponse<TransactionHistoryDto>> lastHistory(
            @RequestBody @Valid LastTransactionHistoryRequest request
    );

    @PostMapping(
            value = "/transaction/filter-history",
            consumes = "application/json",
            produces = "application/json"
    )
    ResponseEntity<PagingBaseResponse<TransactionHistoryDto>> filterHistory(
            @RequestBody @Valid TransactionHistoryFilterRequest request
    );
}

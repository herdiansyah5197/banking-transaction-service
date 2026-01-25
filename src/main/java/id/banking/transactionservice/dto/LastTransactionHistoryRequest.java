package id.banking.transactionservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@Data
public class LastTransactionHistoryRequest extends PagingBaseRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = -3339375400419560538L;

    @Schema(description = "account number ", example = "1110000002")
    @NonNull
    private String accountNumber;


}

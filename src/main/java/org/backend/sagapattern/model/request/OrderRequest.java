package org.backend.sagapattern.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class OrderRequest {

    private Double amount;
    private Integer customerId;
}

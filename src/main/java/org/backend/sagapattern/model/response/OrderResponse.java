package org.backend.sagapattern.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
public class OrderResponse {

    private UUID uuid;
    private String status;
}

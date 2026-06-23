package com.bai03.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderSummaryDTO {

    @JsonProperty("total_spent")
    private Double totalSpent;

    @JsonProperty("purchased_items")
    private List<String> purchasedItems;
}

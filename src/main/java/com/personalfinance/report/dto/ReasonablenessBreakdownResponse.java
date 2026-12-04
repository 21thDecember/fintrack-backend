package com.personalfinance.report.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReasonablenessBreakdownResponse {
    private String reasonableness; // REASONABLE, NORMAL, UNREASONABLE, UNRATED
    private String label;
    private Long totalAmount;
    private Long transactionCount;
    private Double percentage;
}

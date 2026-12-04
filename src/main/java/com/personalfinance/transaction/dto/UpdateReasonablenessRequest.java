package com.personalfinance.transaction.dto;

import com.personalfinance.transaction.entity.Reasonableness;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateReasonablenessRequest {
    private Reasonableness reasonableness;
}

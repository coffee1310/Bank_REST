package com.example.bank_rest.dto;

import com.example.bank_rest.dto.enums.FraudIndicator;
import com.example.bank_rest.dto.enums.FraudRiskLevel;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class FraudRisk {

    private FraudRiskLevel riskLevel;
    private int riskScore;
    private List<FraudIndicator> indicators;
    private boolean isHighRisk;
    private String recommendation;

    public boolean requiresVerification() {
        return riskLevel == FraudRiskLevel.HIGH || riskLevel == FraudRiskLevel.MEDIUM;
    }
}

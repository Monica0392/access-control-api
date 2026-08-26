package com.accesscontrol.api.domain.model;

import com.accesscontrol.api.domain.enums.DenialReason;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AccessValidationResult {

    private final boolean authorized;
    private final DenialReason reason;
    private final String residentName;
    private final String apartment;
    private final String zoneName;
    private final String portfolioStatus;

    public String getReasonMessage() {
        return reason.getMessage();
    }
}

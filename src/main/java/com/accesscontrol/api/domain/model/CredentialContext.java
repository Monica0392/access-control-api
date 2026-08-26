package com.accesscontrol.api.domain.model;

import com.accesscontrol.api.domain.enums.PortfolioStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class CredentialContext {

    private final UUID credentialId;
    private final String uid;
    private final boolean active;
    private final UUID conjuntoId;
    private final UUID residentId;
    private final String residentName;
    private final boolean residentActive;
    private final UUID apartmentId;
    private final String apartmentTower;
    private final String apartmentNumber;
    private final Short portfolioStatusId;
    private final PortfolioStatus portfolioStatus;
}

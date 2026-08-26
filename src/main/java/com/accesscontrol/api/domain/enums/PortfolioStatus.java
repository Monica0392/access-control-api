package com.accesscontrol.api.domain.enums;

public enum PortfolioStatus {
    PAGADO,
    PENDIENTE,
    MULTADO,
    SUSPENDIDO;

    public boolean allowsAccess() {
        return this == PAGADO;
    }
}

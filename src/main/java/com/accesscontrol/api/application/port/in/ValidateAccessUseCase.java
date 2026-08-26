package com.accesscontrol.api.application.port.in;

import com.accesscontrol.api.domain.model.AccessValidationResult;

public interface ValidateAccessUseCase {

    AccessValidationResult validate(String uid, String deviceId);
}

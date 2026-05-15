package com.tradingsim.platform.aiask.service;

import com.tradingsim.platform.aiask.dto.AiAskRequest;
import com.tradingsim.platform.aiask.dto.AiAskResponse;

public interface AiAskService {
    AiAskResponse ask(Long userId, AiAskRequest request);
}

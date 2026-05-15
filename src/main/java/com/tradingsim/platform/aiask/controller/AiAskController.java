package com.tradingsim.platform.aiask.controller;

import com.tradingsim.platform.aiask.dto.AiAskRequest;
import com.tradingsim.platform.aiask.dto.AiAskResponse;
import com.tradingsim.platform.aiask.service.AiAskService;
import com.tradingsim.platform.common.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai-ask")
public class AiAskController {

    private final AiAskService aiAskService;

    public AiAskController(AiAskService aiAskService) {
        this.aiAskService = aiAskService;
    }

    @PostMapping
    public AiAskResponse ask(@Valid @RequestBody AiAskRequest request) {
        return aiAskService.ask(SecurityUtils.currentUserId(), request);
    }
}

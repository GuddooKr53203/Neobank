package com.neobank.controller;

import com.neobank.dto.RewardResponse;
import com.neobank.service.CurrentUserService;
import com.neobank.service.RewardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rewards")
@Tag(name = "Reward Management", description = "Sprint 2 FR-4 Rewards APIs")
public class RewardController {
    private final RewardService rewardService;
    private final CurrentUserService currentUserService;

    public RewardController(RewardService rewardService, CurrentUserService currentUserService) {
        this.rewardService = rewardService;
        this.currentUserService = currentUserService;
    }

    @Operation(summary = "Get my reward balance")
    @GetMapping("/me")
    public RewardResponse getMyReward() {
        var user = currentUserService.getCurrentUser();
        return rewardService.getOrCreateReward(user.getId());
    }

    @Operation(summary = "Get reward balance by user id")
    @GetMapping("/{userId}")
    public RewardResponse get(@PathVariable Long userId) {
        return rewardService.getMyReward(userId);
    }
}
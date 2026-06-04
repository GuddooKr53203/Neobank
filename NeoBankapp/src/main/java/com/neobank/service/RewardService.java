package com.neobank.service;

import com.neobank.dto.RewardResponse;
import com.neobank.entity.Reward;
import com.neobank.entity.User;
import com.neobank.repository.RewardRepository;
import com.neobank.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RewardService {
    private final RewardRepository rewardRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    public RewardService(RewardRepository rewardRepository, UserRepository userRepository, CurrentUserService currentUserService) {
        this.rewardRepository = rewardRepository;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public RewardResponse getMyReward(Long userId) {
        currentUserService.assertOwner(userId);
        return getOrCreateReward(userId);
    }

    @Transactional
    public RewardResponse getOrCreateReward(Long userId) {
        Reward reward = rewardRepository.findByUser_Id(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
            Reward r = new Reward();
            r.setUser(user);
            r.setPointsBalance(0);
            return rewardRepository.save(r);
        });
        return new RewardResponse(userId, reward.getPointsBalance(), reward.getLastUpdated());
    }

    @Transactional
    public void addPoints(Long userId, int delta) {
        Reward reward = rewardRepository.findByUser_Id(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
            Reward r = new Reward();
            r.setUser(user);
            r.setPointsBalance(0);
            return rewardRepository.save(r);
        });

        int next = reward.getPointsBalance() + delta;
        if (next < 0) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Points balance cannot be negative");
        }
        reward.setPointsBalance(next);
        rewardRepository.save(reward);
    }
}
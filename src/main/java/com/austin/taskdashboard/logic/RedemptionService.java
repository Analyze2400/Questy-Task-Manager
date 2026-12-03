package com.austin.taskdashboard.logic;

import com.austin.taskdashboard.data.BountyRepository;
import com.austin.taskdashboard.data.RewardRepository;
import com.austin.taskdashboard.model.Bounty;
import com.austin.taskdashboard.model.BountyRewardType;
import com.austin.taskdashboard.model.Difficulty;
import com.austin.taskdashboard.model.IngredientCategory;
import com.austin.taskdashboard.model.Priority;
import com.austin.taskdashboard.model.Reward;
import com.austin.taskdashboard.model.TaskType;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RedemptionService {

    private final RewardRepository rewardRepository;
    private final BountyRepository bountyRepository;
    private final Random random;

    public RedemptionService(RewardRepository rewardRepository, BountyRepository bountyRepository) {
        this.rewardRepository = rewardRepository;
        this.bountyRepository = bountyRepository;
        this.random = new Random();
    }

    public RedemptionResult redeemReward(Reward reward) {
        try {
            if (!rewardRepository.canRedeem(reward)) {
                return RedemptionResult.failure("Not enough currency or ingredients to redeem this reward.");
            }
            rewardRepository.redeem(reward);
            return RedemptionResult.success();
        } catch (SQLException | IllegalStateException e) {
            return RedemptionResult.failure("Redemption failed: " + e.getMessage());
        }
    }

    public RedemptionResult claimBounty(Bounty bounty) {
        if (!bounty.isClaimable()) {
            return RedemptionResult.failure("This bounty isn't claimable right now.");
        }

        try {
            IngredientCategory rolled = null;
            if (bounty.getRewardType() == BountyRewardType.RANDOM_INGREDIENT) {
                rolled = rollRandomCategory();
            }
            bountyRepository.claimBounty(bounty, rolled);

            if (rolled != null) {
                return RedemptionResult.success(rolled.getCategoryKind() + ": " + rolled);
            }
            return RedemptionResult.success();
        } catch (SQLException e) {
            return RedemptionResult.failure("Claim failed: " + e.getMessage());
        }
    }

    private IngredientCategory rollRandomCategory() {
        List<IngredientCategory> all = new ArrayList<>();
        all.addAll(List.of(Difficulty.values()));
        all.addAll(List.of(TaskType.values()));
        all.addAll(List.of(Priority.values()));
        return all.get(random.nextInt(all.size()));
    }
}
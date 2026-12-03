package com.austin.taskdashboard.logic;

import com.austin.taskdashboard.data.BountyRepository;
import com.austin.taskdashboard.model.Bounty;
import com.austin.taskdashboard.model.IngredientCategory;
import com.austin.taskdashboard.model.RequirementType;
import com.austin.taskdashboard.model.Task;

import java.sql.SQLException;
import java.util.List;

public class BountyProgressService {

    private final BountyRepository bountyRepository;

    public BountyProgressService(BountyRepository bountyRepository) {
        this.bountyRepository = bountyRepository;
    }

    /**
     * Updates progress on every active bounty affected by a just-completed
     * task: currency bounties gain the amount earned, ingredient bounties
     * gain progress if the task's difficulty, type, or priority matches
     * the bounty's target category.
     */
    public void recordTaskCompletion(Task task, int currencyEarned) throws SQLException {
        List<Bounty> activeBounties = bountyRepository.findActive();

        for (Bounty bounty : activeBounties) {
            if (bounty.isClaimed() || bounty.isExpired()) {
                continue;
            }

            if (bounty.getRequirementType() == RequirementType.CURRENCY) {
                bounty.addProgress(currencyEarned);
                bountyRepository.updateProgress(bounty);
            } else {
                IngredientCategory target = bounty.getTargetIngredientCategory();
                if (target.equals(task.getDifficulty())
                        || target.equals(task.getType())
                        || target.equals(task.getPriority())) {
                    bounty.addProgress(1);
                    bountyRepository.updateProgress(bounty);
                }
            }
        }
    }
}
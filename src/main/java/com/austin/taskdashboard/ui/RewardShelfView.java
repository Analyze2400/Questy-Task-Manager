package com.austin.taskdashboard.ui;

import com.austin.taskdashboard.data.RewardRepository;
import com.austin.taskdashboard.logic.RedemptionResult;
import com.austin.taskdashboard.logic.RedemptionService;
import com.austin.taskdashboard.model.IngredientRequirement;
import com.austin.taskdashboard.model.Reward;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.List;

public class RewardShelfView extends VBox {

    private final RewardRepository rewardRepository;
    private final RedemptionService redemptionService;
    private final Runnable onRewardRedeemed;
    private final VBox rewardContainer;

    public RewardShelfView(RewardRepository rewardRepository, RedemptionService redemptionService, Runnable onRewardRedeemed) {
        this.rewardRepository = rewardRepository;
        this.redemptionService = redemptionService;
        this.onRewardRedeemed = onRewardRedeemed;

        setSpacing(8);

        Label header = new Label("Rewards");
        header.setStyle("-fx-font-size: 13px; -fx-text-fill: gray;");

        rewardContainer = new VBox(6);
        rewardContainer.setPadding(new Insets(4));

        ScrollPane scrollPane = new ScrollPane(rewardContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        getChildren().addAll(header, scrollPane);

        refresh();
    }

    public void refresh() {
        rewardContainer.getChildren().clear();

        try {
            List<Reward> rewards = rewardRepository.findAll();

            if (rewards.isEmpty()) {
                rewardContainer.getChildren().add(new Label("No rewards yet."));
                return;
            }

            for (Reward reward : rewards) {
                rewardContainer.getChildren().add(buildRewardRow(reward));
            }
        } catch (SQLException e) {
            rewardContainer.getChildren().add(new Label("Couldn't load rewards."));
            e.printStackTrace();
        }
    }

    private HBox buildRewardRow(Reward reward) {
        HBox row = new HBox(8);

        VBox info = new VBox(2);
        Label name = new Label(reward.getName());
        name.setStyle("-fx-font-size: 13px;");
        info.getChildren().add(name);

        if (reward.hasCurrencyCost()) {
            info.getChildren().add(smallLabel(reward.getCurrencyCost() + " currency"));
        }
        if (reward.hasRecipe()) {
            info.getChildren().add(smallLabel(describeRecipe(reward)));
        }

        Button redeemButton = new Button("Redeem");
        redeemButton.setStyle("-fx-font-size: 11px;");

        boolean redeemable = tryCanRedeem(reward);
        redeemButton.setDisable(!redeemable);

        redeemButton.setOnAction(event -> {
            RedemptionResult result = redemptionService.redeemReward(reward);
            if (!result.successful()) {
                showAlert(Alert.AlertType.INFORMATION, "Not quite", result.message());
            } else {
                try {
                    rewardRepository.delete(reward.getId());
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                showAlert(Alert.AlertType.INFORMATION, "Reward claimed",
                        "Congrats! You've redeemed " + reward.getName() + ", enjoy!");
                if (onRewardRedeemed != null) {
                    onRewardRedeemed.run();
                }
            }
            refresh();
        });

        HBox.setHgrow(info, Priority.ALWAYS);
        row.getChildren().addAll(info, redeemButton);
        return row;
    }

    private boolean tryCanRedeem(Reward reward) {
        try {
            return rewardRepository.canRedeem(reward);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private String describeRecipe(Reward reward) {
        StringBuilder sb = new StringBuilder();
        for (IngredientRequirement req : reward.getRecipe().getRequirements()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(req.count()).append("x ").append(req.category());
        }
        return sb.toString();
    }

    private Label smallLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 11px; -fx-text-fill: gray;");
        return label;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
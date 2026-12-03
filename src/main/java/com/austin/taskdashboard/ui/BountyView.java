package com.austin.taskdashboard.ui;

import com.austin.taskdashboard.data.BountyRepository;
import com.austin.taskdashboard.logic.RedemptionResult;
import com.austin.taskdashboard.logic.RedemptionService;
import com.austin.taskdashboard.model.Bounty;
import com.austin.taskdashboard.model.BountyPeriod;
import com.austin.taskdashboard.model.RequirementType;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.List;

public class BountyView extends HBox {

    private final BountyRepository bountyRepository;
    private final RedemptionService redemptionService;
    private final Runnable onBountyClaimed;

    private final VBox dailyColumn;
    private final VBox weeklyColumn;

    public BountyView(BountyRepository bountyRepository, RedemptionService redemptionService, Runnable onBountyClaimed) {
        this.bountyRepository = bountyRepository;
        this.redemptionService = redemptionService;
        this.onBountyClaimed = onBountyClaimed;

        setSpacing(10);

        dailyColumn = new VBox(6);
        weeklyColumn = new VBox(6);

        VBox dailySection = buildColumnSection("Daily", dailyColumn);
        VBox weeklySection = buildColumnSection("Weekly", weeklyColumn);

        HBox.setHgrow(dailySection, Priority.ALWAYS);
        HBox.setHgrow(weeklySection, Priority.ALWAYS);

        getChildren().addAll(dailySection, weeklySection);

        refresh();
    }

    private VBox buildColumnSection(String title, VBox listContainer) {
        Label header = new Label(title);
        header.setStyle("-fx-font-size: 12px; -fx-text-fill: gray;");

        listContainer.setPadding(new Insets(4));

        ScrollPane scrollPane = new ScrollPane(listContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        VBox section = new VBox(6, header, scrollPane);
        VBox.setVgrow(section, Priority.ALWAYS);
        return section;
    }

    public void refresh() {
        dailyColumn.getChildren().clear();
        weeklyColumn.getChildren().clear();

        try {
            List<Bounty> bounties = bountyRepository.findActive();

            boolean anyDaily = false;
            boolean anyWeekly = false;

            for (Bounty bounty : bounties) {
                VBox card = buildBountyCard(bounty);
                if (bounty.getPeriod() == BountyPeriod.DAILY) {
                    dailyColumn.getChildren().add(card);
                    anyDaily = true;
                } else {
                    weeklyColumn.getChildren().add(card);
                    anyWeekly = true;
                }
            }

            if (!anyDaily) {
                dailyColumn.getChildren().add(new Label("No daily bounties."));
            }
            if (!anyWeekly) {
                weeklyColumn.getChildren().add(new Label("No weekly bounties."));
            }
        } catch (SQLException e) {
            dailyColumn.getChildren().add(new Label("Couldn't load bounties."));
            e.printStackTrace();
        }
    }

    private VBox buildBountyCard(Bounty bounty) {
        VBox box = new VBox(4);
        box.setStyle("-fx-border-color: lightgray; -fx-border-width: 0.5; -fx-padding: 6;");

        Label name = new Label(bounty.getName());
        name.setStyle("-fx-font-size: 12px;");
        name.setWrapText(true);

        Label requirement = smallLabel(describeRequirement(bounty));
        requirement.setWrapText(true);

        HBox actionRow = new HBox(8);
        VBox info = new VBox(2, name, requirement);
        Button claimButton = new Button("Claim");
        claimButton.setStyle("-fx-font-size: 10px;");
        claimButton.setDisable(!bounty.isClaimable());

        claimButton.setOnAction(event -> {
            RedemptionResult result = redemptionService.claimBounty(bounty);
            if (!result.successful()) {
                showAlert(Alert.AlertType.INFORMATION, "Not quite", result.message());
            } else {
                String rewardDescription = result.message() != null
                        ? result.message()
                        : bounty.getRewardCurrencyAmount() + " currency";
                showAlert(Alert.AlertType.INFORMATION, "Bounty claimed",
                        "Congrats! You've claimed \"" + bounty.getName() + "\" and earned " + rewardDescription + "!");
                if (onBountyClaimed != null) {
                    onBountyClaimed.run();
                }
            }
            refresh();
        });

        HBox.setHgrow(info, Priority.ALWAYS);
        actionRow.getChildren().addAll(info, claimButton);

        int target = bounty.getRequirementType() == RequirementType.CURRENCY
                ? bounty.getTargetCurrency()
                : bounty.getTargetIngredientCount();

        double progress = target == 0 ? 0.0 : Math.min(1.0, (double) bounty.getCurrentProgress() / target);

        ProgressBar progressBar = new ProgressBar(progress);
        progressBar.setMaxWidth(Double.MAX_VALUE);

        Label progressLabel = smallLabel(bounty.getCurrentProgress() + " / " + target);

        box.getChildren().addAll(actionRow, progressBar, progressLabel);
        return box;
    }

    private String describeBountyReward(Bounty bounty) {
        if (bounty.getRewardType() == com.austin.taskdashboard.model.BountyRewardType.CURRENCY) {
            return bounty.getRewardCurrencyAmount() + " currency";
        }
        return "a random ingredient";
    }

    private String describeRequirement(Bounty bounty) {
        if (bounty.getRequirementType() == RequirementType.CURRENCY) {
            return "Earn " + bounty.getTargetCurrency() + " currency";
        }
        return "Collect " + bounty.getTargetIngredientCount() + "x " + bounty.getTargetIngredientCategory();
    }

    private Label smallLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 10px; -fx-text-fill: gray;");
        return label;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
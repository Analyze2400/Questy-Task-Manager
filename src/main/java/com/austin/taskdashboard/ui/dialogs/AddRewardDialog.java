package com.austin.taskdashboard.ui.dialogs;

import com.austin.taskdashboard.model.Difficulty;
import com.austin.taskdashboard.model.IngredientCategory;
import com.austin.taskdashboard.model.IngredientRequirement;
import com.austin.taskdashboard.model.Priority;
import com.austin.taskdashboard.model.Recipe;
import com.austin.taskdashboard.model.Reward;
import com.austin.taskdashboard.model.TaskType;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;

public class AddRewardDialog extends Dialog<Reward> {

    private final TextField nameField;
    private final TextField currencyCostField;
    private final ComboBox<IngredientCategory> categoryBox;
    private final Spinner<Integer> countSpinner;
    private final ListView<String> ingredientListView;

    private final List<IngredientRequirement> recipeRequirements = new ArrayList<>();

    public AddRewardDialog() {
        setTitle("New reward");
        setHeaderText("Add a new reward");

        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        nameField = new TextField();
        nameField.setPromptText("Reward name");

        currencyCostField = new TextField();
        currencyCostField.setPromptText("0");

        categoryBox = new ComboBox<>();
        categoryBox.getItems().addAll(Difficulty.values());
        categoryBox.getItems().addAll(TaskType.values());
        categoryBox.getItems().addAll(Priority.values());
        categoryBox.setValue(Difficulty.EASY);
        categoryBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(IngredientCategory category) {
                if (category == null) {
                    return "";
                }
                String kindLabel = switch (category.getCategoryKind()) {
                    case "DIFFICULTY" -> "Difficulty";
                    case "TYPE" -> "Type";
                    case "PRIORITY" -> "Priority";
                    default -> category.getCategoryKind();
                };
                return kindLabel + ": " + category;
            }

            @Override
            public IngredientCategory fromString(String string) {
                return null;
            }
        });

        countSpinner = new Spinner<>(1, 20, 1);
        countSpinner.setEditable(true);
        countSpinner.setPrefWidth(70);

        Button addIngredientButton = new Button("+ Add ingredient");
        addIngredientButton.setOnAction(event -> addIngredient());

        ingredientListView = new ListView<>();
        ingredientListView.setPrefHeight(100);

        Button removeIngredientButton = new Button("Remove selected");
        removeIngredientButton.setOnAction(event -> removeSelectedIngredient());

        GridPane basicsGrid = new GridPane();
        basicsGrid.setHgap(10);
        basicsGrid.setVgap(10);
        basicsGrid.add(new Label("Name:"), 0, 0);
        basicsGrid.add(nameField, 1, 0);
        basicsGrid.add(new Label("Currency cost:"), 0, 1);
        basicsGrid.add(currencyCostField, 1, 1);

        HBox ingredientPicker = new HBox(6, categoryBox, countSpinner, addIngredientButton);

        VBox recipeSection = new VBox(8,
                new Label("Recipe (optional):"),
                ingredientPicker,
                ingredientListView,
                removeIngredientButton
        );
        recipeSection.setPadding(new Insets(10, 0, 0, 0));

        VBox content = new VBox(15, basicsGrid, recipeSection);
        content.setPadding(new Insets(20));

        getDialogPane().setContent(content);

        setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                return buildReward();
            }
            return null;
        });
    }

    private void addIngredient() {
        IngredientRequirement requirement = new IngredientRequirement(
                categoryBox.getValue(),
                countSpinner.getValue()
        );
        recipeRequirements.add(requirement);
        refreshIngredientList();
    }

    private void removeSelectedIngredient() {
        int selectedIndex = ingredientListView.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            recipeRequirements.remove(selectedIndex);
            refreshIngredientList();
        }
    }

    private void refreshIngredientList() {
        ingredientListView.getItems().clear();
        for (IngredientRequirement req : recipeRequirements) {
            ingredientListView.getItems().add(req.count() + "x " + req.category());
        }
    }

    private Reward buildReward() {
        String name = nameField.getText();
        if (name == null || name.isBlank()) {
            return null;
        }

        int currencyCost = 0;
        String costText = currencyCostField.getText();
        if (costText != null && !costText.isBlank()) {
            try {
                currencyCost = Integer.parseInt(costText.trim());
            } catch (NumberFormatException e) {
                return null;
            }
        }

        Recipe recipe = null;
        if (!recipeRequirements.isEmpty()) {
            recipe = new Recipe();
            for (IngredientRequirement req : recipeRequirements) {
                recipe.addRequirement(req);
            }
        }

        return new Reward(name.trim(), currencyCost, recipe);
    }
}
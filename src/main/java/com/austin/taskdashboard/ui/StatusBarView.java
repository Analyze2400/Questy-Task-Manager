package com.austin.taskdashboard.ui;

import com.austin.taskdashboard.data.CurrencyRepository;
import com.austin.taskdashboard.data.PantryRepository;
import com.austin.taskdashboard.model.IngredientCategory;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

import java.sql.SQLException;
import java.util.Map;

public class StatusBarView extends HBox {

    private final CurrencyRepository currencyRepository;
    private final PantryRepository pantryRepository;
    private final Label currencyLabel;
    private final HBox ingredientLabelsBox;

    public StatusBarView(CurrencyRepository currencyRepository, PantryRepository pantryRepository) {
        this.currencyRepository = currencyRepository;
        this.pantryRepository = pantryRepository;

        setSpacing(28);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(10, 0, 0, 60));
        setMaxWidth(Double.MAX_VALUE);

        currencyLabel = new Label();
        currencyLabel.getStyleClass().add("status-currency");

        ingredientLabelsBox = new HBox(20);
        ingredientLabelsBox.setAlignment(Pos.CENTER);
        HBox.setHgrow(ingredientLabelsBox, Priority.ALWAYS);

        getChildren().addAll(currencyLabel, ingredientLabelsBox);

        refresh();
    }

    public void refresh() {
        try {
            int balance = currencyRepository.getBalance();
            currencyLabel.setText(balance + " currency");
        } catch (SQLException e) {
            currencyLabel.setText("? currency");
            e.printStackTrace();
        }

        ingredientLabelsBox.getChildren().clear();
        try {
            Map<IngredientCategory, Integer> counts = pantryRepository.getAllCounts();
            for (Map.Entry<IngredientCategory, Integer> entry : counts.entrySet()) {
                Label label = new Label(entry.getKey() + ": " + entry.getValue());
                label.getStyleClass().add("status-ingredient");
                ingredientLabelsBox.getChildren().add(label);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
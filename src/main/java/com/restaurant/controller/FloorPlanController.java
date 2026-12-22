package com.restaurant.controller;

import com.restaurant.app.Navigation;
import javafx.fxml.FXML;
import javafx.scene.layout.FlowPane;

/** Plan de salle visuel (mêmes cartes que la liste, disposées dans une « salle »). [KHAWLA] */
public class FloorPlanController {

    @FXML private FlowPane floorPane;

    @FXML
    private void initialize() { TableController.refresh(floorPane, 170); }

    @FXML
    private void onList() { Navigation.goTo("tables"); }
}

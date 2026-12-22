package com.restaurant.controller;

import com.restaurant.app.Navigation;
import com.restaurant.model.RestaurantTable;
import com.restaurant.model.enums.TableStatus;
import com.restaurant.service.TableService;
import com.restaurant.session.UserSession;
import com.restaurant.util.DemoData;
import com.restaurant.util.UiHelper;
import javafx.fxml.FXML;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.List;

/** Liste des tables sous forme de cartes colorées. [KHAWLA] */
public class TableController {

    @FXML private FlowPane tablesPane;

    private static final TableService SERVICE = new TableService();

    @FXML
    private void initialize() { refresh(tablesPane, 160); }

    @FXML
    private void onFloorPlan() { Navigation.goTo("floorplan"); }

    /** Charge les tables (base ou démo) et remplit le conteneur avec des cartes. Utilisé aussi par FloorPlanController. */
    static void refresh(FlowPane pane, double cardWidth) {
        pane.getChildren().clear();
        for (RestaurantTable t : loadTables()) {
            pane.getChildren().add(createCard(t, cardWidth, () -> refresh(pane, cardWidth)));
        }
    }

    static List<RestaurantTable> loadTables() {
        if (!UserSession.isDemoMode()) {
            try {
                return SERVICE.findAll();
            } catch (SQLException | RuntimeException | LinkageError e) {
                UserSession.setDemoMode(true);
            }
        }
        return DemoData.tables();
    }

    private static VBox createCard(RestaurantTable t, double width, Runnable onChanged) {
        String status = t.getStatut().name().toLowerCase();
        var icon = new javafx.scene.image.ImageView(getImage(status));
        icon.setFitWidth(96);
        icon.setPreserveRatio(true);
        Label number = new Label("Table " + t.getNumero());
        number.getStyleClass().add("table-card-number");

        VBox card = new VBox(4, icon, number, new Label(statusLabel(t.getStatut())));
        card.getStyleClass().addAll("table-card", "table-card-" + status);
        card.setPrefWidth(width);
        card.setMinWidth(width);

        ContextMenu menu = new ContextMenu();
        for (TableStatus s : TableStatus.values()) {
            MenuItem item = new MenuItem(statusLabel(s));
            item.setOnAction(e -> changeStatus(t, s, onChanged));
            menu.getItems().add(item);
        }
        card.setOnMouseClicked(e -> menu.show(card, e.getScreenX(), e.getScreenY()));
        return card;
    }

    private static javafx.scene.image.Image getImage(String status) {
        return new javafx.scene.image.Image(TableController.class.getResource("/images/maquette/table-" + status + ".png").toExternalForm());
    }

    private static void changeStatus(RestaurantTable t, TableStatus s, Runnable onChanged) {
        try {
            if (UserSession.isDemoMode()) t.setStatut(s);
            else SERVICE.changeStatus(t, s);
            onChanged.run();
        } catch (SQLException | RuntimeException ex) {
            UiHelper.error("Erreur", ex.getMessage());
        }
    }

    static String statusLabel(TableStatus s) {
        switch (s) {
            case LIBRE:    return "Libre";
            case OCCUPEE:  return "Occupée";
            default:       return "Réservée";
        }
    }
}

package com.restaurant.controller;

import com.restaurant.service.StatisticsService;
import com.restaurant.session.UserSession;
import com.restaurant.util.UiHelper;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.sql.SQLException;
import java.time.LocalDate;
import static com.restaurant.util.Views.*;

/** Rapports de la maquette. Ventes et commandes du mois en cours viennent de la base. [KHAWLA] */
public class StatisticsController {
    @FXML private VBox root;
    private final AreaChart<String, Number> chart = new AreaChart<>(new CategoryAxis(), new NumberAxis());

    @FXML
    private void initialize() {
        ToggleGroup group = new ToggleGroup();
        HBox tabs = new HBox(8);
        for (String name : new String[]{"Ventes", "Commandes", "Clients", "Produits"}) {
            ToggleButton b = new ToggleButton(name);
            b.getStyleClass().setAll("tab-chip");
            b.setToggleGroup(group);
            b.setOnAction(e -> { b.setSelected(true); load(name); });
            tabs.getChildren().add(b);
        }
        ((ToggleButton) tabs.getChildren().get(0)).setSelected(true);
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        load("Ventes");

        LocalDate today = LocalDate.now();
        DatePicker from = new DatePicker(today.withDayOfMonth(1));
        DatePicker to = new DatePicker(today.withDayOfMonth(today.lengthOfMonth()));
        from.setDisable(true); // filtre par période : pas encore branché
        to.setDisable(true);
        VBox left = new VBox(8, label("Évolution", "section-title"), chart);
        left.getStyleClass().add("card");
        HBox.setHgrow(left, Priority.ALWAYS);
        VBox top = new VBox(14, label("Top plats", "section-title"),
            plat("pizza", "Pizza Margherita", 28), plat("burger", "Burger Royal", 24), plat("salade", "Salade César", 20));
        top.getStyleClass().add("card");
        top.setMinWidth(320);
        HBox head = new HBox(8, title("Rapports et statistiques", "Analysez les performances de votre restaurant"), spacer(), from, to);
        root.getChildren().addAll(head, tabs, new HBox(14, left, top));
    }

    private void load(String metric) {
        double[] values = {2000, 1850, 3000, 3200}; // exemple
        if (!metric.equals("Ventes")) values = new double[]{18, 22, 27, 24};
        String[] names = {"S1", "S2", "S3", "S4"};
        if (!UserSession.isDemoMode() && (metric.equals("Ventes") || metric.equals("Commandes"))) {
            try {
                StatisticsService stats = new StatisticsService();
                LocalDate today = LocalDate.now();
                Number v = metric.equals("Ventes")
                    ? stats.revenueByMonth(today.getYear()).getOrDefault(today.getMonthValue(), 0.0)
                    : stats.ordersByMonth(today.getYear()).getOrDefault(today.getMonthValue(), 0);
                values = new double[]{v.doubleValue()};
                names = new String[]{UiHelper.MONTHS_FR[today.getMonthValue() - 1]};
            } catch (SQLException | RuntimeException e) {
                UserSession.setDemoMode(true);
            }
        }
        XYChart.Series<String, Number> s = new XYChart.Series<>();
        for (int i = 0; i < values.length; i++) s.getData().add(new XYChart.Data<>(names[i], values[i]));
        chart.getData().clear();
        chart.getData().add(s);
    }

    private HBox plat(String img, String name, int percent) {
        ProgressBar bar = new ProgressBar(percent / 100.0);
        bar.setPrefWidth(160);
        return new HBox(10, dish(img, 44), new VBox(4, new Label(name), bar), spacer(), new Label(percent + "%"));
    }
}

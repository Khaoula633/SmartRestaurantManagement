package com.restaurant.controller;

import com.restaurant.util.UiHelper;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import com.restaurant.service.StatisticsService;
import com.restaurant.session.UserSession;
import javafx.scene.chart.*;
import java.sql.SQLException;
import static com.restaurant.util.Views.*;

/** Tableau de bord de la maquette. Commandes et revenus viennent de la base ; le reste est un exemple. [KHAWLA] */
public class DashboardController {
    @FXML private VBox root;

    @FXML
    private void initialize() {
        String orders = "24", revenue = "3 420 DH";
        if (!UserSession.isDemoMode()) {
            try {
                StatisticsService stats = new StatisticsService();
                orders = UiHelper.number(stats.ordersToday());
                revenue = UiHelper.money(stats.revenueToday());
            } catch (SQLException | RuntimeException e) {
                UserSession.setDemoMode(true);
            }
        }
        HBox cards = new HBox(14,
            card("menu", "c-orange", "Commandes aujourd’hui", orders, "↑ +12%"),
            card("cashier", "c-green", "Revenus aujourd’hui", revenue, "↑ +18%"),
            card("users", "c-purple", "Clients servis", "22", "↑ +10%"),
            card("star", "c-blue", "Avis moyens", "4.8 ★", ""));

        AreaChart<String, Number> chart = new AreaChart<>(new CategoryAxis(), new NumberAxis(0, 4000, 1000));
        ((NumberAxis) chart.getYAxis()).setAutoRanging(!UserSession.isDemoMode());
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        String[] days = {"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"};
        int[] sales = {1700, 1750, 2500, 2850, 2750, 3800, 3000};
        for (int i = 0; i < days.length; i++) serie.getData().add(new XYChart.Data<>(days[i], sales[i]));
        chart.getData().add(serie);
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        VBox left = new VBox(8, label("Ventes des 7 derniers jours", "section-title"), chart);
        left.getStyleClass().add("card");
        HBox.setHgrow(left, Priority.ALWAYS);

        VBox recent = new VBox(new HBox(label("Commandes récentes", "section-title"), spacer(), seeAll()),
            row("pizza", "#1048", "360 DH", "Servie", "badge-actif"),
            row("salade", "#1047", "280 DH", "En cours", "badge-reservee"),
            row("burger", "#1046", "420 DH", "En cours", "badge-reservee"));
        recent.getStyleClass().add("card");
        recent.setMinWidth(330);
        root.getChildren().addAll(title("Tableau de bord", "Vue d’ensemble de votre restaurant"), cards, new HBox(14, left, recent));
    }

    private Hyperlink seeAll() {
        Hyperlink link = new Hyperlink("Voir tout →");
        link.setOnAction(e -> com.restaurant.app.Navigation.goTo("orders"));
        return link;
    }

    private VBox card(String icon, String color, String name, String value, String delta) {
        Region r = new Region();
        r.getStyleClass().addAll("icon", "i-" + icon);
        VBox box = new VBox(r, label(name, "muted"), label(value, "stat-value"), label(UserSession.isDemoMode() ? delta : "", "stat-delta"));
        box.getStyleClass().addAll("stat-card", color);
        box.setPrefWidth(200);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private HBox row(String img, String id, String total, String status, String badge) {
        HBox h = new HBox(dish(img, 44), label(id, "res-name"), spacer(), new Label(total), UiHelper.badge(status, badge));
        h.getStyleClass().add("list-row");
        return h;
    }
}

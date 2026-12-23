package com.restaurant.controller;

import com.restaurant.app.Navigation;
import com.restaurant.model.User;
import com.restaurant.session.AccessControl;
import com.restaurant.session.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Cadre commun : barre latérale + barre du haut + zone de contenu. [KHAWLA] */
public class MainLayoutController {

    @FXML private VBox sidebar;
    @FXML private StackPane content;
    @FXML private Label userLabel;
    @FXML private Label avatarLabel;
    @FXML private Label demoLabel;

    @FXML
    private void initialize() {
        User user = UserSession.getCurrentUser();
        if (user != null) {
            String prenom = user.getPrenom() == null ? "" : user.getPrenom();
            userLabel.setText(prenom + " ▾");
            avatarLabel.setText(prenom.isEmpty() ? "?" : prenom.substring(0, 1).toUpperCase());
        }
        // N'affiche que les boutons autorisés pour le rôle connecté
        for (Node node : sidebar.getChildren()) {
            if (node instanceof Button && !"logout".equals(node.getId())) {
                boolean allowed = AccessControl.canAccess(node.getId());
                node.setVisible(allowed);
                node.setManaged(allowed);
            }
        }
        demoLabel.setVisible(UserSession.isDemoMode());
        demoLabel.setManaged(UserSession.isDemoMode());
    }

    /** Clic sur un bouton de la barre latérale : son id = nom du fichier FXML. */
    @FXML
    private void onNavigate(ActionEvent event) {
        String page = ((Node) event.getSource()).getId();
        if ("logout".equals(page)) {
            UserSession.logout();
            Navigation.goTo("login");
        } else {
            Navigation.goTo(page);
        }
    }

    public void show(String page) {
        ScrollPane scroll = new ScrollPane(Navigation.loadPage(page));
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.getStyleClass().add("page-scroll");
        content.getChildren().setAll(scroll);

        String active = AccessControl.section(page);
        for (Node node : sidebar.getChildren()) {
            if (node instanceof Button) {
                node.getStyleClass().remove("sidebar-button-active");
                if (active.equals(node.getId())) {
                    node.getStyleClass().add("sidebar-button-active");
                }
            }
        }
    }
}
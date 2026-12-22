package com.restaurant.controller;

import com.restaurant.model.User;
import com.restaurant.model.enums.RoleType;
import com.restaurant.service.UserService;
import com.restaurant.session.UserSession;
import com.restaurant.util.DemoData;
import com.restaurant.util.UiHelper;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Callback;

import java.sql.SQLException;
import java.util.function.Function;

/** Gestion des utilisateurs (liste, recherche, ajout, modification, suppression). [KHAWLA] */
public class UserController {

    @FXML private TextField searchField;
    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, User> colPhoto, colNom, colLogin, colRole, colStatut, colActions;

    private final UserService userService = new UserService();
    private final ObservableList<User> data = FXCollections.observableArrayList();
    private FilteredList<User> filtered;
    private boolean demo;

    @FXML
    private void initialize() {
        colPhoto.setCellFactory(cell(u -> UiHelper.avatar(UiHelper.initials(u.getPrenom(), u.getNom()), u.getId())));
        colNom.setCellFactory(cell(u -> new Label((nz(u.getPrenom()) + " " + nz(u.getNom())).trim())));
        colLogin.setCellFactory(cell(u -> new Label(nz(u.getLogin()))));
        colRole.setCellFactory(cell(u -> UiHelper.badge(UiHelper.roleLabel(u.getRole()), "badge-role")));
        colStatut.setCellFactory(cell(u -> u.isActif()
            ? UiHelper.badge("Actif", "badge-actif") : UiHelper.badge("Inactif", "badge-inactif")));
        colActions.setCellFactory(cell(this::actionButtons));
        for (TableColumn<User, User> c : java.util.List.of(colPhoto, colNom, colLogin, colRole, colStatut, colActions)) {
            c.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue()));
        }

        filtered = new FilteredList<>(data, u -> true);
        usersTable.setItems(filtered);
        searchField.textProperty().addListener((obs, old, text) -> filtered.setPredicate(u -> matches(u, text)));
        load();
    }

    private void load() {
        demo = UserSession.isDemoMode();
        if (!demo) {
            try {
                data.setAll(userService.findAll());
                return;
            } catch (SQLException | RuntimeException | LinkageError e) {
                demo = true;
                UserSession.setDemoMode(true);
            }
        }
        data.setAll(DemoData.users());
    }

    private boolean matches(User u, String text) {
        if (text == null || text.isBlank()) return true;
        String t = text.toLowerCase().trim();
        return (nz(u.getPrenom()) + " " + nz(u.getNom())).toLowerCase().contains(t)
            || nz(u.getLogin()).toLowerCase().contains(t)
            || UiHelper.roleLabel(u.getRole()).toLowerCase().contains(t);
    }

    private static String nz(String s) { return s == null ? "" : s; }

    private static Callback<TableColumn<User, User>, TableCell<User, User>> cell(Function<User, Node> builder) {
        return col -> new TableCell<User, User>() {
            @Override
            protected void updateItem(User u, boolean empty) {
                super.updateItem(u, empty);
                setText(null);
                setGraphic(empty || u == null ? null : builder.apply(u));
            }
        };
    }

    private Node actionButtons(User u) {
        Button edit = new Button("✎");
        edit.getStyleClass().add("btn-icon-edit");
        edit.setOnAction(e -> openDialog(u));
        Button delete = new Button("✕");
        delete.getStyleClass().add("btn-icon-delete");
        delete.setOnAction(e -> onDelete(u));
        HBox box = new HBox(8, edit, delete);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    @FXML
    private void onAdd(ActionEvent event) { openDialog(null); }

    private void onDelete(User u) {
        User me = UserSession.getCurrentUser();
        if (me != null && me.getId() == u.getId() && !demo) {
            UiHelper.error("Suppression impossible", "Vous ne pouvez pas supprimer votre propre compte.");
            return;
        }
        if (!UiHelper.confirm("Supprimer", "Supprimer l'utilisateur « " + u.getLogin() + " » ?")) return;
        if (demo) {
            data.remove(u);
            return;
        }
        try {
            boolean deleted = userService.deleteOrDeactivate(u);
            if (!deleted) {
                UiHelper.info("Compte désactivé",
                    "Cet utilisateur est lié à des commandes ou réservations : son compte a été désactivé.");
            }
            load();
        } catch (SQLException e) {
            UiHelper.error("Erreur base de données", e.getMessage());
        }
    }

    /** existing = null pour un ajout, sinon modification. */
    private void openDialog(User existing) {
        boolean creation = existing == null;
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(creation ? "Ajouter un utilisateur" : "Modifier l'utilisateur");
        DialogPane pane = dialog.getDialogPane();
        if (usersTable.getScene() != null) pane.getStylesheets().addAll(usersTable.getScene().getStylesheets());
        ButtonType saveType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        pane.getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        TextField prenom = field(creation ? "" : existing.getPrenom());
        TextField nom = field(creation ? "" : existing.getNom());
        TextField login = field(creation ? "" : existing.getLogin());
        PasswordField password = new PasswordField();
        password.getStyleClass().add("form-field");
        password.setPromptText(creation ? "Au moins 6 caractères" : "Laisser vide pour ne pas changer");
        ComboBox<RoleType> role = new ComboBox<>(FXCollections.observableArrayList(RoleType.values()));
        role.setConverter(new javafx.util.StringConverter<RoleType>() {
            @Override public String toString(RoleType r) { return UiHelper.roleLabel(r); }
            @Override public RoleType fromString(String s) { return null; }
        });
        role.setValue(creation ? RoleType.SERVEUR : existing.getRole());
        role.setMaxWidth(Double.MAX_VALUE);
        CheckBox actif = new CheckBox("Compte actif");
        actif.setSelected(creation || existing.isActif());
        Label error = new Label();
        error.setStyle("-fx-text-fill: #DC2626;");
        error.setWrapText(true);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.setPrefWidth(380);
        grid.addRow(0, new Label("Prénom"), prenom);
        grid.addRow(1, new Label("Nom"), nom);
        grid.addRow(2, new Label("Identifiant"), login);
        grid.addRow(3, new Label("Mot de passe"), password);
        grid.addRow(4, new Label("Rôle"), role);
        grid.add(actif, 1, 5);
        grid.add(error, 0, 6, 2, 1);
        pane.setContent(grid);

        Button save = (Button) pane.lookupButton(saveType);
        save.addEventFilter(ActionEvent.ACTION, ev -> {
            User u = creation ? new User() : existing;
            u.setPrenom(prenom.getText().trim());
            u.setNom(nom.getText().trim());
            u.setLogin(login.getText().trim());
            u.setRole(role.getValue());
            u.setActif(actif.isSelected());
            try {
                if (demo) {
                    if (u.getPrenom().isEmpty() || u.getLogin().isEmpty()) {
                        throw new IllegalArgumentException("Prénom et identifiant sont obligatoires.");
                    }
                    if (creation) {
                        u.setId(data.stream().mapToInt(User::getId).max().orElse(0) + 1);
                        data.add(u);
                    } else {
                        usersTable.refresh();
                    }
                } else if (creation) {
                    userService.create(u, password.getText());
                } else {
                    userService.update(u, password.getText());
                }
            } catch (IllegalArgumentException | SQLException ex) {
                String msg = ex.getMessage();
                if (ex instanceof SQLException && msg != null && msg.toLowerCase().contains("duplicate")) {
                    msg = "Cet identifiant existe déjà.";
                }
                error.setText(msg);
                ev.consume(); // garde la fenêtre ouverte
            }
        });

        dialog.showAndWait();
        if (!demo) load();
    }

    private TextField field(String value) {
        TextField tf = new TextField(value == null ? "" : value);
        tf.getStyleClass().add("form-field");
        return tf;
    }
}

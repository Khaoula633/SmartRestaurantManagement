package com.restaurant.controller;

import com.restaurant.model.Category;
import com.restaurant.model.Dish;
import com.restaurant.service.CategoryService;
import com.restaurant.service.DishService;
import com.restaurant.service.ServiceException;
import com.restaurant.util.UiUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Écran menu.fxml : cartes de plats (comme la maquette), recherche, filtres,
 * ajout / modification / activation / suppression (F-21, F-22, F-25).
 *
 * Photos : placez dishes/<id>.jpg (ou .png) dans src/main/resources/images/dishes/.
 */
public class MenuController {

    @FXML private TextField searchField;
    @FXML private ComboBox<Category> categoryFilter;
    @FXML private ComboBox<String> availabilityFilter;
    @FXML private FlowPane cardsPane;
    @FXML private Label countLabel;

    private final DishService dishService = new DishService();
    private final CategoryService categoryService = new CategoryService();

    private static final Category ALL = new Category(0, "Toutes les catégories", null);

    @FXML
    private void initialize() {
        availabilityFilter.getItems().addAll("Tous les plats", "Disponibles", "Indisponibles");
        availabilityFilter.getSelectionModel().selectFirst();
        loadCategoryFilter();

        searchField.textProperty().addListener((o, a, b) -> refresh());
        categoryFilter.valueProperty().addListener((o, a, b) -> refresh());
        availabilityFilter.valueProperty().addListener((o, a, b) -> refresh());
        refresh();
    }

    private void loadCategoryFilter() {
        try {
            Category current = categoryFilter.getValue();
            List<Category> list = new ArrayList<>();
            list.add(ALL);
            list.addAll(categoryService.getAll());
            categoryFilter.getItems().setAll(list);
            categoryFilter.setValue(current != null && list.contains(current) ? current : ALL);
        } catch (ServiceException e) {
            UiUtil.error(e.getMessage());
        }
    }

    private void refresh() {
        Category cat = categoryFilter.getValue();
        Integer catId = cat == null || cat == ALL ? null : cat.getId();
        int idx = availabilityFilter.getSelectionModel().getSelectedIndex();
        Boolean available = idx == 1 ? Boolean.TRUE : idx == 2 ? Boolean.FALSE : null;
        try {
            List<Dish> dishes = dishService.search(searchField.getText(), catId, available);
            cardsPane.getChildren().clear();
            for (Dish d : dishes) cardsPane.getChildren().add(buildCard(d));
            countLabel.setText(dishes.size() + " plat(s)");
        } catch (ServiceException e) {
            UiUtil.error(e.getMessage());
        }
    }

    // ------------------------------------------------------------------ cartes

    private Node buildCard(Dish d) {
        VBox card = new VBox(6);
        card.getStyleClass().add("dish-card");
        if (!d.isAvailable()) card.getStyleClass().add("dish-card-off");
        card.setPrefWidth(230);

        Label name = new Label(d.getName());
        name.getStyleClass().add("dish-name");
        name.setWrapText(true);
        Label price = new Label(UiUtil.fmt(d.getPrice()) + " DH");
        price.getStyleClass().add("dish-price");
        Label cat = new Label(d.getCategoryName());
        cat.getStyleClass().add("muted");
        Label badge = new Label(d.isAvailable() ? "Disponible" : "Indisponible");
        badge.getStyleClass().add(d.isAvailable() ? "badge-ok" : "badge-off");

        Button edit = new Button("Modifier");
        edit.getStyleClass().add("secondary-button");
        edit.setOnAction(e -> showDishDialog(d));
        Button toggle = new Button(d.isAvailable() ? "Désactiver" : "Activer");
        toggle.getStyleClass().add("secondary-button");
        toggle.setOnAction(e -> toggleAvailability(d));
        Button del = new Button("Supprimer");
        del.getStyleClass().add("danger-button");
        del.setOnAction(e -> deleteDish(d));
        HBox actions = new HBox(6, edit, toggle, del);
        actions.setAlignment(Pos.CENTER_LEFT);

        HBox top = new HBox(8, price, badge);
        top.setAlignment(Pos.CENTER_LEFT);
        card.getChildren().addAll(buildImage(d), name, top, cat, actions);
        return card;
    }

    private Node buildImage(Dish d) {
        for (String ext : new String[]{"jpg", "jpeg", "png"}) {
            URL url = getClass().getResource("/images/dishes/" + d.getId() + "." + ext);
            if (url != null) {
                ImageView iv = new ImageView(new Image(url.toExternalForm(), 218, 130, false, true));
                iv.setFitWidth(218);
                iv.setFitHeight(130);
                return iv;
            }
        }
        StackPane placeholder = new StackPane(new Label("🍽"));
        placeholder.getStyleClass().add("dish-image-placeholder");
        placeholder.setPrefSize(218, 130);
        return placeholder;
    }

    private void toggleAvailability(Dish d) {
        try {
            dishService.setAvailable(d.getId(), !d.isAvailable());
            refresh();
        } catch (ServiceException e) {
            UiUtil.error(e.getMessage());
        }
    }

    private void deleteDish(Dish d) {
        if (!UiUtil.confirm("Supprimer le plat « " + d.getName() + " » ?")) return;
        try {
            dishService.delete(d.getId());
            refresh();
        } catch (ServiceException e) {
            UiUtil.error(e.getMessage());
        }
    }

    // ------------------------------------------------------------------ ajout / modification

    @FXML
    private void onAddDish() {
        showDishDialog(null);
    }

    private void showDishDialog(Dish existing) {
        List<Category> categories;
        try {
            categories = categoryService.getAll();
        } catch (ServiceException e) {
            UiUtil.error(e.getMessage());
            return;
        }
        if (categories.isEmpty()) {
            UiUtil.info("Créez d'abord une catégorie (écran « Catégories »).");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Ajouter un plat" : "Modifier le plat");
        ButtonType okType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okType, ButtonType.CANCEL);

        TextField nameField = new TextField();
        ComboBox<Category> categoryBox = new ComboBox<>();
        categoryBox.getItems().setAll(categories);
        TextField priceField = new TextField();
        priceField.setPromptText("ex. 80");
        TextArea descArea = new TextArea();
        descArea.setPrefRowCount(3);
        descArea.setWrapText(true);
        CheckBox availableBox = new CheckBox("Disponible");
        availableBox.setSelected(true);

        if (existing != null) {
            nameField.setText(existing.getName());
            categories.stream().filter(c -> c.getId() == existing.getCategoryId()).findFirst().ifPresent(categoryBox::setValue);
            priceField.setText(UiUtil.fmt(existing.getPrice()));
            descArea.setText(existing.getDescription());
            availableBox.setSelected(existing.isAvailable());
        } else {
            categoryBox.getSelectionModel().selectFirst();
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));
        grid.addRow(0, new Label("Nom *"), nameField);
        grid.addRow(1, new Label("Catégorie *"), categoryBox);
        grid.addRow(2, new Label("Prix (DH) *"), priceField);
        grid.addRow(3, new Label("Description"), descArea);
        grid.add(availableBox, 1, 4);
        dialog.getDialogPane().setContent(grid);

        // En cas d'erreur de saisie, on garde la fenêtre ouverte.
        Button ok = (Button) dialog.getDialogPane().lookupButton(okType);
        ok.addEventFilter(ActionEvent.ACTION, ev -> {
            try {
                Dish d = existing != null ? existing : new Dish();
                d.setName(nameField.getText());
                d.setCategoryId(categoryBox.getValue() == null ? 0 : categoryBox.getValue().getId());
                d.setPrice(UiUtil.parseDecimal(priceField.getText(), "Le prix"));
                d.setDescription(descArea.getText());
                d.setAvailable(availableBox.isSelected());
                if (existing == null) dishService.add(d); else dishService.update(d);
            } catch (ServiceException ex) {
                UiUtil.error(ex.getMessage());
                ev.consume();
            }
        });

        if (dialog.showAndWait().filter(b -> b == okType).isPresent()) refresh();
    }
}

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
import javafx.stage.FileChooser;

import java.io.File;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Écran menu.fxml : cartes de plats, recherche, filtres,
 * ajout / modification / activation / suppression (F-21, F-22, F-25).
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
        card.setPrefWidth(260); // élargi pour éviter que les boutons soient coupés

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
        // 1. Priorité au chemin enregistré dans la base de données (ex: uploads/plats/...)
        String dbPath = d.getImagePath();
        if (dbPath != null && !dbPath.isBlank()) {
            File f = new File(dbPath);
            if (f.exists()) {
                ImageView iv = new ImageView(new Image(f.toURI().toString(), 248, 130, false, true));
                iv.setFitWidth(248);
                iv.setFitHeight(130);
                return iv;
            }
        }

        // 2. Sinon, cherche dans src/main/resources/images/dishes/<id>.jpg
        for (String ext : new String[]{"jpg", "jpeg", "png"}) {
            URL url = getClass().getResource("/images/dishes/" + d.getId() + "." + ext);
            if (url != null) {
                ImageView iv = new ImageView(new Image(url.toExternalForm(), 248, 130, false, true));
                iv.setFitWidth(248);
                iv.setFitHeight(130);
                return iv;
            }
        }

        // 3. Sinon, affiche l'icône par défaut
        StackPane placeholder = new StackPane(new Label("🍽"));
        placeholder.getStyleClass().add("dish-image-placeholder");
        placeholder.setPrefSize(248, 130);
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

        // Sélecteur d'image (à l'intérieur du dialogue)
        final String[] selectedImagePath = { existing != null ? existing.getImagePath() : null };
        Button chooseImageBtn = new Button("Choisir une image");
        Label imageLabel = new Label("Aucune image");
        ImageView preview = new ImageView();
        preview.setFitWidth(100);
        preview.setFitHeight(70);
        preview.setPreserveRatio(true);

        if (selectedImagePath[0] != null && !selectedImagePath[0].isBlank()) {
            File f = new File(selectedImagePath[0]);
            if (f.exists()) {
                imageLabel.setText(f.getName());
                preview.setImage(new Image(f.toURI().toString()));
            }
        }

        chooseImageBtn.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Choisir une photo du plat");
            fc.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg")
            );
            File file = fc.showOpenDialog(chooseImageBtn.getScene().getWindow());
            if (file != null) {
                try {
                    Path destDir = Path.of("uploads", "plats");
                    Files.createDirectories(destDir);
                    String fileName = System.currentTimeMillis() + "_" + file.getName();
                    Path destFile = destDir.resolve(fileName);
                    Files.copy(file.toPath(), destFile, StandardCopyOption.REPLACE_EXISTING);

                    selectedImagePath[0] = destFile.toString();
                    imageLabel.setText(file.getName());
                    preview.setImage(new Image(destFile.toUri().toString()));
                } catch (Exception ex) {
                    UiUtil.error("Erreur lors de la copie de l'image : " + ex.getMessage());
                }
            }
        });

        HBox imageBox = new HBox(10, chooseImageBtn, imageLabel, preview);
        imageBox.setAlignment(Pos.CENTER_LEFT);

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
        grid.addRow(4, new Label("Image"), imageBox);
        grid.add(availableBox, 1, 5);
        dialog.getDialogPane().setContent(grid);

        Button ok = (Button) dialog.getDialogPane().lookupButton(okType);
        ok.addEventFilter(ActionEvent.ACTION, ev -> {
            try {
                Dish d = existing != null ? existing : new Dish();
                d.setName(nameField.getText());
                d.setCategoryId(categoryBox.getValue() == null ? 0 : categoryBox.getValue().getId());
                d.setPrice(UiUtil.parseDecimal(priceField.getText(), "Le prix"));
                d.setDescription(descArea.getText());
                d.setAvailable(availableBox.isSelected());
                d.setImagePath(selectedImagePath[0]); // sauvegarde le chemin pour la BDD
                if (existing == null) dishService.add(d); else dishService.update(d);
            } catch (ServiceException ex) {
                UiUtil.error(ex.getMessage());
                ev.consume();
            }
        });

        if (dialog.showAndWait().filter(b -> b == okType).isPresent()) refresh();
    }

    @FXML
    private void onOpenCategories() {
        try {
            javafx.scene.Parent root = javafx.fxml.FXMLLoader.load(getClass().getResource("/fxml/categories.fxml"));
            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setTitle("Gestion des catégories");
            stage.setScene(new javafx.scene.Scene(root, 900, 520));
            stage.showAndWait();
            loadCategoryFilter();
            refresh();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onOpenRecipes() {
        try {
            javafx.scene.Parent root = javafx.fxml.FXMLLoader.load(getClass().getResource("/fxml/recipes.fxml"));
            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setTitle("Gestion des recettes");
            stage.setScene(new javafx.scene.Scene(root, 900, 520));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
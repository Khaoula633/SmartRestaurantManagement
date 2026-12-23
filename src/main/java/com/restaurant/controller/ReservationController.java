package com.restaurant.controller;

import com.restaurant.model.Reservation;
import com.restaurant.model.RestaurantTable;
import com.restaurant.service.ReservationService;
import com.restaurant.session.UserSession;
import com.restaurant.util.DemoData;
import com.restaurant.util.UiHelper;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Réservations : calendrier + liste du jour + création. [KHAWLA] */
public class ReservationController {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH:mm");

    @FXML private StackPane calendarHolder;
    @FXML private Label dateTitle;
    @FXML private VBox listBox;

    private final ReservationService service = new ReservationService();
    private static final String[] MONTHS = {"Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
        "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"};
    private static final String[] DAY_NAMES = {"Lu", "Ma", "Me", "Je", "Ve", "Sa", "Di"};

    private LocalDate selected = LocalDate.now();
    private YearMonth shownMonth = YearMonth.now();

    @FXML
    private void initialize() {
        drawCalendar();
        showDay();
    }

    private LocalDate selectedDate() { return selected; }

    /** Calendrier mensuel (lundi en premier), jour sélectionné en orange. */
    private void drawCalendar() {
        Button prev = new Button("‹");
        prev.getStyleClass().add("cal-nav");
        prev.setOnAction(e -> { shownMonth = shownMonth.minusMonths(1); drawCalendar(); });
        Button next = new Button("›");
        next.getStyleClass().add("cal-nav");
        next.setOnAction(e -> { shownMonth = shownMonth.plusMonths(1); drawCalendar(); });
        Label title = new Label(MONTHS[shownMonth.getMonthValue() - 1] + " " + shownMonth.getYear());
        title.getStyleClass().add("cal-title");
        Region sp1 = new Region();
        Region sp2 = new Region();
        HBox.setHgrow(sp1, Priority.ALWAYS);
        HBox.setHgrow(sp2, Priority.ALWAYS);
        HBox header = new HBox(6, prev, sp1, title, sp2, next);
        header.setAlignment(Pos.CENTER);

        GridPane grid = new GridPane();
        grid.setHgap(2);
        grid.setVgap(4);
        grid.setAlignment(Pos.CENTER);
        for (int c = 0; c < 7; c++) {
            Label d = new Label(DAY_NAMES[c]);
            d.getStyleClass().add("cal-dayname");
            d.setMinWidth(36);
            grid.add(d, c, 0);
        }
        LocalDate first = shownMonth.atDay(1);
        LocalDate day = first.minusDays(first.getDayOfWeek().getValue() - 1); // lundi de la 1re semaine
        for (int r = 1; r <= 6; r++) {
            for (int c = 0; c < 7; c++) {
                final LocalDate date = day;
                Button b = new Button(String.valueOf(date.getDayOfMonth()));
                b.getStyleClass().add("cal-day");
                if (!YearMonth.from(date).equals(shownMonth)) b.getStyleClass().add("cal-day-other");
                if (date.equals(LocalDate.now())) b.getStyleClass().add("cal-day-today");
                if (date.equals(selected)) b.getStyleClass().add("cal-day-selected");
                b.setOnAction(e -> {
                    selected = date;
                    shownMonth = YearMonth.from(date);
                    drawCalendar();
                    showDay();
                });
                grid.add(b, c, r);
                day = day.plusDays(1);
            }
        }
        VBox box = new VBox(12, header, grid);
        calendarHolder.getChildren().setAll(box);
    }

    private void showDay() {
        LocalDate date = selectedDate();
        dateTitle.setText("Réservations du " + DAY.format(date));
        listBox.getChildren().clear();
        List<Reservation> list = load(date);
        if (list.isEmpty()) {
            Label empty = new Label("Aucune réservation ce jour.");
            empty.getStyleClass().add("muted");
            listBox.getChildren().add(empty);
            return;
        }
        for (Reservation r : list) listBox.getChildren().add(row(r));
    }

    private List<Reservation> load(LocalDate date) {
        if (!UserSession.isDemoMode()) {
            try {
                return service.findByDate(date);
            } catch (SQLException | RuntimeException | LinkageError e) {
                UserSession.setDemoMode(true);
            }
        }
        return DemoData.reservations(date);
    }

    private HBox row(Reservation r) {
        Label time = new Label(HOUR.format(r.getDateReservation()));
        time.getStyleClass().add("res-time");
        Label name = new Label(r.getNomClient());
        name.getStyleClass().add("res-name");
        Label table = new Label("Table " + r.getTableNumero());
        table.getStyleClass().add("muted");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label pers = new Label(r.getNbPersonnes() + " pers.");
        HBox row = new HBox(14, time, name, table, spacer, pers);
        row.getStyleClass().add("res-row");
        row.setAlignment(Pos.CENTER_LEFT);
        if (!UserSession.isDemoMode()) {
            Button cancel = new Button("✕");
            cancel.getStyleClass().add("btn-icon-delete");
            cancel.setOnAction(e -> {
                if (!UiHelper.confirm("Annuler", "Annuler la réservation de " + r.getNomClient() + " ?")) return;
                try {
                    service.cancel(r.getId());
                    showDay();
                } catch (SQLException ex) {
                    UiHelper.error("Erreur base de données", ex.getMessage());
                }
            });
            row.getChildren().add(cancel);
        }
        return row;
    }

    @FXML
    private void onNew(ActionEvent event) {
        List<RestaurantTable> tables = TableController.loadTables();
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Nouvelle réservation");
        DialogPane pane = dialog.getDialogPane();
        if (calendarHolder.getScene() != null) pane.getStylesheets().addAll(calendarHolder.getScene().getStylesheets());
        ButtonType saveType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        pane.getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        TextField name = new TextField();
        name.getStyleClass().add("form-field");
        TextField phone = new TextField();
        phone.getStyleClass().add("form-field");
        phone.setPromptText("Optionnel");
        Spinner<Integer> persons = new Spinner<>(1, 20, 2);
        persons.setMaxWidth(Double.MAX_VALUE);
        List<String> hours = new ArrayList<>();
        for (int h = 11; h <= 23; h++) {
            hours.add(HOUR.format(LocalTime.of(h, 0)));
            hours.add(HOUR.format(LocalTime.of(h, 30)));
        }
        ComboBox<String> hour = new ComboBox<>(FXCollections.observableArrayList(hours));
        hour.setValue("20:00");
        hour.setMaxWidth(Double.MAX_VALUE);
        ComboBox<RestaurantTable> table = new ComboBox<>(FXCollections.observableArrayList(tables));
        if (!tables.isEmpty()) table.setValue(tables.get(0));
        table.setMaxWidth(Double.MAX_VALUE);
        Label error = new Label();
        error.setStyle("-fx-text-fill: #DC2626;");
        error.setWrapText(true);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.setPrefWidth(380);
        grid.addRow(0, new Label("Date"), new Label(DAY.format(selectedDate())));
        grid.addRow(1, new Label("Client"), name);
        grid.addRow(2, new Label("Téléphone"), phone);
        grid.addRow(3, new Label("Personnes"), persons);
        grid.addRow(4, new Label("Heure"), hour);
        grid.addRow(5, new Label("Table"), table);
        grid.add(error, 0, 6, 2, 1);
        pane.setContent(grid);

        Button save = (Button) pane.lookupButton(saveType);
        save.addEventFilter(ActionEvent.ACTION, ev -> {
            Reservation r = new Reservation();
            r.setNomClient(name.getText().trim());
            r.setTelephone(phone.getText().trim());
            r.setNbPersonnes(persons.getValue() == null ? 0 : persons.getValue());
            r.setDateReservation(LocalDateTime.of(selectedDate(), LocalTime.parse(hour.getValue())));
            if (UserSession.getCurrentUser() != null && !UserSession.isDemoMode()) {
                r.setCreePar(UserSession.getCurrentUser().getId());
            }
            try {
                RestaurantTable t = table.getValue();
                if (UserSession.isDemoMode()) {
                    if (r.getNomClient().isEmpty()) throw new IllegalArgumentException("Le nom du client est obligatoire.");
                    if (t == null) throw new IllegalArgumentException("Choisissez une table.");
                    r.setTableId(t.getId());
                    r.setTableNumero(t.getNumero());
                    DemoData.addReservation(r);
                } else {
                    service.create(r, t);
                }
            } catch (IllegalArgumentException | SQLException ex) {
                error.setText(ex.getMessage());
                ev.consume();
            }
        });

        dialog.showAndWait();
        showDay();
    }
}

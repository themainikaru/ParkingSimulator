package com.parking;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import com.parking.model.ExitReceipt;
import com.parking.model.ParkingSession;
import com.parking.service.FileEventLog;
import com.parking.service.ParkingService;
import com.parking.service.VirtualClock;
import com.parking.ui.DetailsPanel;
import com.parking.ui.Formatters;
import com.parking.ui.ParkingBoard;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

public final class ParkingApplication extends Application {
    private VirtualClock clock;

    private ParkingService service;
    private Timeline ticker;
    private DetailsPanel detailsPanel;
    private ListView<String> eventList;
    private ParkingBoard board;
    private Label timeValue;
    private Label freeValue;
    private Label occupiedValue;
    private Label dailyRevenueValue;
    private Label totalRevenueValue;
    private Label messageValue;
    private int selectedSlot = -1;
    private boolean closed;

    @Override
    public void start(Stage stage) {
        clock = new VirtualClock();
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");
        VBox top = new VBox(14);
        top.setPadding(new Insets(20, 24, 16, 24));
        top.getChildren().addAll(createHeader(), createMetrics());
        root.setTop(top);

        detailsPanel = new DetailsPanel();
        eventList = new ListView<>();
        eventList.getStyleClass().add("event-list");
        eventList.setPlaceholder(new Label("Событий пока нет"));
        eventList.setPrefHeight(390);

        VBox rightPanel = new VBox(14);
        rightPanel.setPrefWidth(350);
        rightPanel.setMinWidth(330);
        rightPanel.setPadding(new Insets(0, 18, 18, 4));
        Label eventsHeading = new Label("Журнал событий");
        eventsHeading.getStyleClass().add("panel-heading");
        VBox eventsCard = new VBox(10, eventsHeading, eventList);
        eventsCard.getStyleClass().add("side-card");
        eventsCard.setPadding(new Insets(16));
        VBox.setVgrow(eventList, Priority.ALWAYS);
        rightPanel.getChildren().addAll(detailsPanel, eventsCard);
        VBox.setVgrow(eventsCard, Priority.ALWAYS);

        try {
            FileEventLog log = new FileEventLog(Path.of("logs"), line -> {
                eventList.getItems().add(line);
                eventList.scrollTo(eventList.getItems().size() - 1);
            });
            service = new ParkingService(clock, log);
        } catch (IOException exception) {
            showStartupError(exception);
            return;
        }

        board = new ParkingBoard(service, this::showSlotDetails, this::showExitDetails, this::showMessage);
        board.addInitialWaitingCars();
        ScrollPane boardScroller = new ScrollPane(board);
        boardScroller.setFitToHeight(false);
        boardScroller.setFitToWidth(false);
        boardScroller.setPannable(true);
        boardScroller.getStyleClass().add("board-scroll");

        HBox center = new HBox(14, boardScroller, rightPanel);
        center.setPadding(new Insets(0, 20, 18, 20));
        HBox.setHgrow(boardScroller, Priority.ALWAYS);
        root.setCenter(center);

        messageValue = new Label("Перетащите автомобиль на свободное место");
        messageValue.getStyleClass().add("status-message");
        BorderPane.setMargin(messageValue, new Insets(0, 24, 12, 24));
        root.setBottom(messageValue);

        Scene scene = new Scene(root, 1440, 920);
        scene.getStylesheets().add(getClass().getResource("/com/parking/parking.css").toExternalForm());
        stage.setTitle("Парковка");
        stage.setMinWidth(1200);
        stage.setMinHeight(760);
        stage.setScene(scene);
        stage.setOnCloseRequest(event -> shutdown());
        stage.show();

        ticker = new Timeline(new KeyFrame(Duration.millis(100), event -> refreshUi()));
        ticker.setCycleCount(Timeline.INDEFINITE);
        ticker.play();
        refreshUi();
    }

    private HBox createHeader() {
        VBox titleBox = new VBox(4);
        Label title = new Label("Парковка");
        title.getStyleClass().add("app-title");
        titleBox.getChildren().addAll(title);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        VBox timeBox = new VBox(3);
        timeBox.setAlignment(Pos.CENTER_RIGHT);
        Label timeCaption = new Label("УЧЕБНОЕ ВРЕМЯ");
        timeCaption.getStyleClass().add("time-caption");
        timeValue = new Label("01.01.2027 08:00:00");
        timeValue.getStyleClass().add("time-value");
        timeBox.getChildren().addAll(timeCaption, timeValue);
        HBox header = new HBox(titleBox, spacer, timeBox);
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    private HBox createMetrics() {
        freeValue = new Label("20");
        occupiedValue = new Label("0");
        dailyRevenueValue = new Label("0 ₽");
        totalRevenueValue = new Label("0 ₽");
        HBox metrics = new HBox(10,
                metricCard("СВОБОДНО", freeValue),
                metricCard("ЗАНЯТО", occupiedValue),
                metricCard("ВЫРУЧКА ЗА УЧЕБНЫЕ СУТКИ", dailyRevenueValue),
                metricCard("ВЫРУЧКА ЗА ВЕСЬ ЗАПУСК", totalRevenueValue));
        return metrics;
    }

    private VBox metricCard(String caption, Label value) {
        VBox card = new VBox(5);
        card.getStyleClass().add("metric-card");
        Label heading = new Label(caption);
        heading.getStyleClass().add("metric-caption");
        value.getStyleClass().add("metric-value");
        card.getChildren().addAll(heading, value);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    private void refreshUi() {
        if (service == null || closed) {
            return;
        }
        try {
            service.refreshTime();
            timeValue.setText(Formatters.dateTime(service.now()));
            freeValue.setText(String.valueOf(service.freeCount()));
            occupiedValue.setText(String.valueOf(service.occupiedCount()));
            dailyRevenueValue.setText(Formatters.money(service.dailyRevenue()));
            totalRevenueValue.setText(Formatters.money(service.totalRevenue()));

            if (selectedSlot > 0) {
                Optional<ParkingSession> session = service.sessionAt(selectedSlot);
                if (session.isPresent()) {
                    ParkingSession active = session.get();
                    detailsPanel.showSession(active, service.now(), service.currentPrice(selectedSlot));
                }
            }
        } catch (RuntimeException exception) {
            showMessage("Ошибка обновления: " + exception.getMessage());
        }
    }

    private void showSlotDetails(int slotNumber) {
        selectedSlot = slotNumber;
        Optional<ParkingSession> session = service.sessionAt(slotNumber);
        if (session.isPresent()) {
            ParkingSession active = session.get();
            detailsPanel.showSession(active, service.now(), service.currentPrice(slotNumber));
        } else {
            detailsPanel.showEmpty(slotNumber);
        }
    }

    private void showExitDetails(ExitReceipt receipt) {
        selectedSlot = -1;
        detailsPanel.showExit(receipt);
    }

    private void showMessage(String message) {
        if (messageValue != null) {
            messageValue.setText(message);
        }
    }

    private void showStartupError(Exception exception) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка запуска");
        alert.setHeaderText("Не удалось создать файл журнала");
        alert.setContentText(exception.getMessage());
        alert.showAndWait();
        Platform.exit();
    }

    private void shutdown() {
        if (closed) {
            return;
        }
        closed = true;
        if (ticker != null) {
            ticker.stop();
        }
        if (service != null) {
            try {
                service.close();
            } catch (IOException | RuntimeException exception) {
                exception.printStackTrace();
            }
        }
    }

    @Override
    public void stop() {
        shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

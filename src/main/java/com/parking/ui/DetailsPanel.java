package com.parking.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import com.parking.model.ExitReceipt;
import com.parking.model.ParkingSession;

import java.time.Duration;
import java.time.LocalDateTime;

public final class DetailsPanel extends VBox {
    private final Label heading = new Label("Место не выбрано");
    private final Label plate = new Label("—");
    private final Label slot = new Label("—");
    private final Label entry = new Label("—");
    private final Label exit = new Label("—");
    private final Label duration = new Label("—");
    private final Label price = new Label("—");
    private final Label status = new Label("Выберите занятое место или автомобиль");

    public DetailsPanel() {
        setSpacing(10);
        setPadding(new Insets(16));
        getStyleClass().add("side-card");
        heading.getStyleClass().add("panel-heading");
        status.getStyleClass().add("muted-text");
        getChildren().addAll(
                heading,
                caption("Автомобиль"), plate,
                caption("Парковочное место"), slot,
                caption("Время въезда"), entry,
                caption("Время выезда"), exit,
                caption("Продолжительность"), duration,
                caption("Оплата"), price,
                status);
    }

    private Label caption(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("field-caption");
        return label;
    }

    public void showEmpty(int slotNumber) {
        heading.setText("Место " + slotNumber + " свободно");
        plate.setText("—");
        slot.setText(String.valueOf(slotNumber));
        entry.setText("—");
        exit.setText("—");
        duration.setText("—");
        price.setText("0 ₽");
        status.setText("Автомобиль не размещён");
    }

    public void showSession(ParkingSession session, LocalDateTime now, long currentPrice) {
        heading.setText("Автомобиль на парковке");
        plate.setText(session.vehicle().plate());
        slot.setText(String.valueOf(session.slotNumber()));
        entry.setText(Formatters.dateTime(session.entryTime()));
        exit.setText("—");
        duration.setText(Formatters.duration(Duration.between(session.entryTime(), now)));
        price.setText(Formatters.money(currentPrice));
        status.setText("Стоимость обновляется по учебному времени");
    }

    public void showExit(ExitReceipt receipt) {
        heading.setText("Последний выезд");
        plate.setText(receipt.session().vehicle().plate());
        slot.setText(String.valueOf(receipt.session().slotNumber()));
        entry.setText(Formatters.dateTime(receipt.session().entryTime()));
        exit.setText(Formatters.dateTime(receipt.exitTime()));
        duration.setText(Formatters.duration(receipt.duration()));
        price.setText(Formatters.money(receipt.amountRubles()));
        status.setText("Оплата учтена один раз");
    }
}

package com.parking.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import com.parking.model.Vehicle;

public final class VehicleCard extends StackPane {
    private static final String[] COLORS = {
            "#547A9B", "#3F7880", "#9B694E", "#6B6E9C",
            "#6E8B60", "#98718B", "#A17C45", "#557F78"
    };

    private final Vehicle vehicle;

    public VehicleCard(Vehicle vehicle) {
        this.vehicle = vehicle;
        setAlignment(Pos.CENTER);
        setPrefSize(126, 54);
        setMinSize(126, 54);
        setMaxSize(126, 54);
        getStyleClass().add("vehicle-card");
        setPickOnBounds(true);

        Rectangle body = new Rectangle(122, 48);
        body.setArcWidth(5);
        body.setArcHeight(5);
        body.setFill(Color.web(COLORS[Math.floorMod(vehicle.colorIndex(), COLORS.length)]));
        body.setStroke(Color.web("#203244"));
        body.setStrokeWidth(1.2);

        Label plate = new Label(vehicle.plate());
        plate.getStyleClass().add("vehicle-plate");
        plate.setMinWidth(94);
        plate.setAlignment(Pos.CENTER);

        getChildren().addAll(body, plate);
    }

    public Vehicle vehicle() {
        return vehicle;
    }
}

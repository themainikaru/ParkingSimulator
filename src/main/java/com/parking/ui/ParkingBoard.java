package com.parking.ui;

import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import com.parking.model.ExitReceipt;
import com.parking.model.Vehicle;
import com.parking.service.ParkingService;

import java.util.HashMap;
import java.util.Map;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

public final class ParkingBoard extends Pane {
    private static final double BOARD_WIDTH = 1010;
    private static final double BOARD_HEIGHT = 790;
    private static final double LOT_X = 18;
    private static final double LOT_Y = 244;
    private static final double LOT_WIDTH = 974;
    private static final double LOT_HEIGHT = 410;
    private static final double SLOT_X = 30;
    private static final double SLOT_Y = 258;
    private static final double SLOT_WIDTH = 185;
    private static final double SLOT_HEIGHT = 91;
    private static final double SLOT_GAP_X = 8;
    private static final double SLOT_GAP_Y = 6;
    private static final double CAR_WIDTH = 126;
    private static final double CAR_HEIGHT = 54;

    private final ParkingService service;
    private final Consumer<Integer> onSlotSelected;
    private final Consumer<ExitReceipt> onCarExited;
    private final Consumer<String> onMessage;
    private final Map<Integer, Rectangle> slotShapes = new HashMap<>();
    private final Map<Integer, VehicleCard> parkedCards = new HashMap<>();
    private final Map<Integer, VehicleCard> waitingCards = new HashMap<>();
    private int selectedSlot = -1;

    public ParkingBoard(
            ParkingService service,
            Consumer<Integer> onSlotSelected,
            Consumer<ExitReceipt> onCarExited,
            Consumer<String> onMessage) {
        this.service = service;
        this.onSlotSelected = onSlotSelected;
        this.onCarExited = onCarExited;
        this.onMessage = onMessage;
        setPrefSize(BOARD_WIDTH, BOARD_HEIGHT);
        setMinSize(BOARD_WIDTH, BOARD_HEIGHT);
        setMaxSize(BOARD_WIDTH, BOARD_HEIGHT);
        setStyle("-fx-background-color: transparent;");
        drawBackgrounds();
        drawSlots();
    }

    public void addInitialWaitingCars() {
        for (int index = 0; index < 12; index++) {
            addWaitingCar(index, service.createVehicle());
        }
    }

    private void drawBackgrounds() {
        Rectangle waitingArea = new Rectangle(18, 38, 974, 174);
        waitingArea.setArcWidth(15);
        waitingArea.setArcHeight(15);
        waitingArea.setFill(Color.web("#F6F8FA"));
        waitingArea.setStroke(Color.web("#CBD5DF"));
        waitingArea.setStrokeWidth(1.2);

        Rectangle parkingArea = new Rectangle(LOT_X, LOT_Y, LOT_WIDTH, LOT_HEIGHT);
        parkingArea.setArcWidth(10);
        parkingArea.setArcHeight(10);
        parkingArea.setFill(Color.web("#E7ECEF"));
        parkingArea.setStroke(Color.web("#566775"));
        parkingArea.setStrokeWidth(2.0);

        Rectangle exitArea = new Rectangle(18, 674, 974, 82);
        exitArea.setArcWidth(12);
        exitArea.setArcHeight(12);
        exitArea.setFill(Color.web("#F3F7F4"));
        exitArea.setStroke(Color.web("#77A187"));
        exitArea.getStrokeDashArray().setAll(8.0, 5.0);

        Label waitingTitle = boardLabel("АВТОМОБИЛИ ДЛЯ ВЪЕЗДА · 12 МЕСТ", 18, 10);
        Label parkingTitle = boardLabel("ПАРКОВКА · 20 МЕСТ", 18, 218);
        Label exitTitle = boardLabel("ЗОНА ВЫЕЗДА · переместите автомобиль так, чтобы он целиком оказался за границей парковки", 40, 705);
        exitTitle.setFont(Font.font(13));
        exitTitle.setTextFill(Color.web("#3D7555"));

        getChildren().addAll(waitingArea, parkingArea, exitArea, waitingTitle, parkingTitle, exitTitle);
    }

    private void drawSlots() {
        for (int number = 1; number <= ParkingService.CAPACITY; number++) {
            final int slotNumber = number;
            int zeroBased = number - 1;
            int column = zeroBased % 5;
            int row = zeroBased / 5;
            double x = SLOT_X + column * (SLOT_WIDTH + SLOT_GAP_X);
            double y = SLOT_Y + row * (SLOT_HEIGHT + SLOT_GAP_Y);

            Rectangle shape = new Rectangle(x, y, SLOT_WIDTH, SLOT_HEIGHT);
            shape.setArcWidth(7);
            shape.setArcHeight(7);
            shape.setFill(Color.web("#F9FBFC"));
            shape.setStroke(Color.web("#A6B2BC"));
            shape.setStrokeWidth(1.1);
            shape.setOnMouseClicked(event -> {
                if (event.getButton() == MouseButton.PRIMARY) {
                    selectSlot(slotNumber);
                }
            });
            slotShapes.put(number, shape);

            Label numberLabel = new Label(String.format(Locale.ROOT, "%02d", number));
            numberLabel.setLayoutX(x + 8);
            numberLabel.setLayoutY(y + 6);
            numberLabel.setFont(Font.font("Arial", 12));
            numberLabel.setTextFill(Color.web("#63717C"));
            numberLabel.setMouseTransparent(true);
            getChildren().addAll(shape, numberLabel);
        }
    }

    private Label boardLabel(String text, double x, double y) {
        Label label = new Label(text);
        label.setLayoutX(x);
        label.setLayoutY(y);
        label.setFont(Font.font("Arial", 13));
        label.setTextFill(Color.web("#34495A"));
        return label;
    }

    private void addWaitingCar(int index, Vehicle vehicle) {
        int column = index % 6;
        int row = index / 6;
        double x = 36 + column * 157;
        double y = 55 + row * 72;
        VehicleCard card = new VehicleCard(vehicle);
        waitingCards.put(index, card);
        installDragHandlers(card, index, null);
        card.relocate(x, y);
        getChildren().add(card);
    }

    private void installDragHandlers(VehicleCard card, Integer waitingIndex, Integer parkedSlot) {
        final double[] pressX = new double[1];
        final double[] pressY = new double[1];
        final double[] originX = new double[1];
        final double[] originY = new double[1];
        final boolean[] dragged = new boolean[1];

        card.addEventHandler(MouseEvent.MOUSE_PRESSED, event -> {
            if (event.getButton() != MouseButton.PRIMARY) {
                return;
            }
            pressX[0] = event.getSceneX();
            pressY[0] = event.getSceneY();
            if (parkedSlot != null) {
                selectSlot(parkedSlot);
            }
            originX[0] = card.getLayoutX();
            originY[0] = card.getLayoutY();
            dragged[0] = false;
            card.toFront();
            event.consume();
        });

        card.addEventHandler(MouseEvent.MOUSE_DRAGGED, event -> {
            if (!event.isPrimaryButtonDown()) {
                return;
            }
            double deltaX = event.getSceneX() - pressX[0];
            double deltaY = event.getSceneY() - pressY[0];
            if (Math.abs(deltaX) + Math.abs(deltaY) > 2.0) {
                dragged[0] = true;
            }
            card.relocate(originX[0] + deltaX, originY[0] + deltaY);
            event.consume();
        });

        card.addEventHandler(MouseEvent.MOUSE_RELEASED, event -> {
            if (event.getButton() != MouseButton.PRIMARY) {
                return;
            }
            if (waitingIndex != null) {
                finishWaitingDrag(card, waitingIndex, originX[0], originY[0], dragged[0]);
            } else if (parkedSlot != null) {
                finishParkedDrag(card, parkedSlot, originX[0], originY[0]);
            }
            event.consume();
        });

    }

    private void finishWaitingDrag(VehicleCard card, int waitingIndex, double originX, double originY, boolean dragged) {
        if (!dragged) {
            card.relocate(originX, originY);
            return;
        }
        Point2D center = new Point2D(card.getLayoutX() + CAR_WIDTH / 2.0, card.getLayoutY() + CAR_HEIGHT / 2.0);
        int targetSlot = findSlotAt(center);
        if (targetSlot < 1) {
            card.relocate(originX, originY);
            onMessage.accept("Для въезда поместите центр автомобиля на свободное место.");
            return;
        }

        if (!service.enter(card.vehicle(), targetSlot)) {
            card.relocate(originX, originY);
            onMessage.accept("Место " + targetSlot + " уже занято.");
            return;
        }

        waitingCards.remove(waitingIndex);
        getChildren().remove(card);
        Point2D slotCenter = slotCenter(targetSlot);
        VehicleCard parkedCard = new VehicleCard(card.vehicle());
        parkedCard.relocate(slotCenter.getX() - CAR_WIDTH / 2.0, slotCenter.getY() - CAR_HEIGHT / 2.0);
        installDragHandlers(parkedCard, null, targetSlot);
        parkedCards.put(targetSlot, parkedCard);
        getChildren().add(parkedCard);
        selectSlot(targetSlot);

        addWaitingCar(waitingIndex, service.createVehicle());
        onMessage.accept(parkedCard.vehicle().plate() + " въехал на место " + targetSlot + ".");
    }

    private void finishParkedDrag(VehicleCard card, int slotNumber, double originX, double originY) {
        double left = card.getLayoutX();
        double top = card.getLayoutY();
        double right = left + CAR_WIDTH;
        double bottom = top + CAR_HEIGHT;
        boolean fullyOutside = right <= LOT_X || left >= LOT_X + LOT_WIDTH
                || bottom <= LOT_Y || top >= LOT_Y + LOT_HEIGHT;

        if (!fullyOutside) {
            Point2D oldCenter = slotCenter(slotNumber);
            card.relocate(oldCenter.getX() - CAR_WIDTH / 2.0, oldCenter.getY() - CAR_HEIGHT / 2.0);
            return;
        }

        Optional<ExitReceipt> receipt = service.exit(slotNumber);
        if (receipt.isEmpty()) {
            card.relocate(originX, originY);
            return;
        }
        parkedCards.remove(slotNumber);
        getChildren().remove(card);
        if (selectedSlot == slotNumber) {
            clearSelection();
        }
        onCarExited.accept(receipt.get());
        onMessage.accept(card.vehicle().plate() + " выехал. Оплачено: " + receipt.get().amountRubles() + " ₽.");
    }

    private int findSlotAt(Point2D point) {
        for (int number = 1; number <= ParkingService.CAPACITY; number++) {
            Rectangle shape = slotShapes.get(number);
            if (shape.contains(point.getX(), point.getY()) && service.sessionAt(number).isEmpty()) {
                return number;
            }
        }
        return -1;
    }

    private Point2D slotCenter(int slotNumber) {
        Bounds bounds = slotShapes.get(slotNumber).getBoundsInParent();
        return new Point2D(bounds.getMinX() + bounds.getWidth() / 2.0,
                bounds.getMinY() + bounds.getHeight() / 2.0);
    }

    private void clearSelection() {
        selectedSlot = -1;
        for (Rectangle shape : slotShapes.values()) {
            shape.setStroke(Color.web("#A6B2BC"));
            shape.setStrokeWidth(1.1);
        }
    }

    private void selectSlot(int slotNumber) {
        selectedSlot = slotNumber;
        for (int number = 1; number <= ParkingService.CAPACITY; number++) {
            Rectangle shape = slotShapes.get(number);
            if (number == selectedSlot) {
                shape.setStroke(Color.web("#1673B8"));
                shape.setStrokeWidth(2.6);
            } else {
                shape.setStroke(Color.web("#A6B2BC"));
                shape.setStrokeWidth(1.1);
            }
        }
        onSlotSelected.accept(slotNumber);
    }
}

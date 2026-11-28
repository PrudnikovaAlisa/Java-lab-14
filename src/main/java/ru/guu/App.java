package ru.guu;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;

public class App extends Application {

    private static final int WINDOW_SIZE = 400;
    private static final double CIRCLE_RADIUS = 50;

    private static final double R0 = 0;
    private static final double K = 70;
    private static final int TURNS = 3;
    private static final double DURATION_SEC = 5.0;

    private final DoubleProperty progress = new SimpleDoubleProperty(0);

    private Timeline timeline;
    private Circle circle;
    private Button pauseButton;
    private Label statusLabel;

    @Override
    public void start(Stage primaryStage) {
        circle = new Circle(CIRCLE_RADIUS, Color.CORAL);
        circle.getStyleClass().add("circle");

        Button startButton = new Button("Начни меня!");
        startButton.getStyleClass().add("button");

        pauseButton = new Button("Пауза");
        pauseButton.getStyleClass().add("button");
        pauseButton.setDisable(true); // до первого запуска недоступна

        statusLabel = new Label("Готово к запуску");
        statusLabel.getStyleClass().add("status");

        buildSpiralTimeline();

        startButton.setOnAction(e -> startAnimation());
        pauseButton.setOnAction(e -> togglePause());

        VBox controls = new VBox(10, startButton, pauseButton, statusLabel);
        controls.setAlignment(Pos.CENTER);

        BorderPane root = new BorderPane();
        root.setCenter(circle);
        root.setBottom(controls);
        root.getStyleClass().add("root");

        Scene scene = new Scene(root, WINDOW_SIZE, WINDOW_SIZE);
        var cssUrl = getClass().getResource("styles.css");
        if (cssUrl == null) {
            throw new IllegalStateException("styles.css не найден в ресурсах");
        }
        scene.getStylesheets().add(cssUrl.toExternalForm());

        primaryStage.setTitle("Стилизация и анимация в JavaFX");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void buildSpiralTimeline() {
        progress.addListener((obs, oldVal, newVal) -> updateCirclePosition(newVal.doubleValue()));

        timeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(progress, 0)),
                new KeyFrame(Duration.seconds(DURATION_SEC), new KeyValue(progress, 1)));

        timeline.setOnFinished(e -> {
            statusLabel.setText("Завершено");
            pauseButton.setDisable(true);
            pauseButton.setText("Пауза");
        });
    }

    private void updateCirclePosition(double t) {
        double r = R0 + K * t;
        double theta = 2 * Math.PI * TURNS * t;
        circle.setTranslateX(r * Math.cos(theta));
        circle.setTranslateY(r * Math.sin(theta));
    }

    private void startAnimation() {
        timeline.stop();
        circle.setTranslateX(0);
        circle.setTranslateY(0);
        statusLabel.setText("Выполняется");
        pauseButton.setDisable(false);
        pauseButton.setText("Пауза");
        timeline.playFromStart();
    }

    private void togglePause() {
        if (timeline.getStatus() == Timeline.Status.RUNNING) {
            timeline.pause();
            statusLabel.setText("Пауза");
            pauseButton.setText("Продолжить");
        } else if (timeline.getStatus() == Timeline.Status.PAUSED) {
            timeline.play();
            statusLabel.setText("Выполняется");
            pauseButton.setText("Пауза");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

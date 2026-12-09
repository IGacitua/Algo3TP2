import game.battle.BattleManager;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.util.Duration;
import ui.components.BoardPane;
import ui.components.InfoPane;
import ui.controls.PlayerActionController;

public class Main extends Application {

    public static final int WINDOW_WIDTH = 1200;
    public static final int WINDOW_HEIGHT = 800;

    private static final double INFORMATION_PANE_RATIO = 0.3;

    // Time between steps: phase changes and each individual unit action.
    private static final Duration STEP_DELAY = Duration.millis(600);

    public static void main(String[] args) {
        launch(args);
    }

    private static void setupUI(BattleManager manager, Stage stage) {
        InfoPane leftPane = new InfoPane(manager);

        PlayerActionController controller =
                new PlayerActionController(manager, leftPane);

        Pane rightPane = new BoardPane(manager, controller);

        GridPane root = new GridPane();

        ColumnConstraints leftCol = new ColumnConstraints();
        leftCol.setPercentWidth(INFORMATION_PANE_RATIO * 100);

        ColumnConstraints rightCol = new ColumnConstraints();
        rightCol.setPercentWidth((1 - INFORMATION_PANE_RATIO) * 100);

        root.getColumnConstraints().addAll(leftCol, rightCol);
        root.addRow(0, leftPane, rightPane);

        // Make both panes fill their cells vertically
        leftPane.setMaxHeight(Double.MAX_VALUE);
        rightPane.setMaxHeight(Double.MAX_VALUE);
        GridPane.setVgrow(leftPane, javafx.scene.layout.Priority.ALWAYS);
        GridPane.setVgrow(rightPane, javafx.scene.layout.Priority.ALWAYS);

        stage.setTitle("Split Window");
        stage.setScene(new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT));
        stage.show();
    }

    private static void startTurnLoop(BattleManager manager) {
        Timeline ticker = new Timeline(
                new KeyFrame(STEP_DELAY, e -> manager.getTurnManager().step())
        );
        ticker.setCycleCount(Animation.INDEFINITE);
        ticker.play();
    }

    @Override
    public void start(Stage stage) {
        BattleManager manager = BattleManager.getInstance();
        setupUI(manager, stage);
        startTurnLoop(manager);
    }
}
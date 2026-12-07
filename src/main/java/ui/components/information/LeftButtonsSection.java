package ui.components.information;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class LeftButtonsSection extends VBox {

    private static final String BACKGROUND_COLOR = "white";

    private static final double PADDING = 10;
    private static final double BUTTON_SPACING = 10;
    private static final double HEIGHT_RATIO = 0.3; // fraction of the section's height
    private static final String BUTTON_STYLE = "-fx-font-size: 16px;";

    private final Button undoButton = new Button("Undo Movement");

    public LeftButtonsSection() {
        setAlignment(Pos.CENTER);
        setPadding(new Insets(PADDING));
        setStyle("-fx-background-color: " + BACKGROUND_COLOR + ";");

        Button quitButton = new Button("Quit Game");
        quitButton.setOnAction(e -> Platform.exit());

        undoButton.setOnAction(e -> {
            // TODO
        });

        HBox row = new HBox(BUTTON_SPACING, quitButton, undoButton);
        row.setAlignment(Pos.CENTER);
        row.setMinHeight(0);
        row.prefHeightProperty().bind(heightProperty().multiply(HEIGHT_RATIO));
        row.setMaxHeight(USE_PREF_SIZE);

        for (Button button : new Button[]{quitButton, undoButton}) {
            button.setStyle(BUTTON_STYLE);
            button.setMinSize(0, 0);
            button.setPrefWidth(0); // equal starting size, so the growth splits evenly
            button.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            HBox.setHgrow(button, Priority.ALWAYS);
        }

        getChildren().add(row);
    }

    /**
     * Enables or disables the "Undo Movement" button.
     */
    public void setUndoDisabled(boolean disabled) {
        undoButton.setDisable(disabled);
    }
}
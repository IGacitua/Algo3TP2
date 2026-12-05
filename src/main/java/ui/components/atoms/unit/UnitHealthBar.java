package ui.components.atoms.unit;

import game.units.Unit;
import game.utils.observer.Observer;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleBinding;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;

import java.util.function.DoubleFunction;

public class UnitHealthBar extends Pane implements Observer<Integer> {

    private final Rectangle fill = new Rectangle();

    private final DoubleProperty current = new SimpleDoubleProperty(0);
    private final DoubleProperty max = new SimpleDoubleProperty(100);
    private final DoubleBinding ratio;

    private final ObjectProperty<DoubleFunction<Paint>> colorFunction =
            new SimpleObjectProperty<>(r -> Color.hsb(r * 120, 0.85, 0.9)); // red -> green

    public UnitHealthBar(Unit unit, double height) {
        setPrefHeight(height);
        setMinHeight(height);
        setMinWidth(0);

        Rectangle background = new Rectangle();
        background.setFill(Color.LIGHTGRAY);
        background.setArcWidth(10);
        background.setArcHeight(10);

        fill.setArcWidth(10);
        fill.setArcHeight(10);

        getChildren().addAll(background, fill);

        background.widthProperty().bind(widthProperty());
        background.heightProperty().bind(heightProperty());
        fill.heightProperty().bind(heightProperty());

        ratio = Bindings.createDoubleBinding(
                () -> Math.max(0, Math.min(1, this.current.get() / this.max.get())),
                this.current,
                this.max);

        fill.widthProperty().bind(widthProperty().multiply(ratio));

        ratio.addListener((obs, o, n) -> updateColor());
        colorFunction.addListener((obs, o, n) -> updateColor());

        this.current.set(unit.getHealth());
        this.max.set(unit.getMaximumHealth());
        unit.observeHealth(this);
        updateColor();
    }


    @Override
    public void notify(Integer health) {
        if (health == null)
            return;

        current.set(health);
    }

    private void updateColor() {
        fill.setFill(colorFunction.get().apply(ratio.get()));
    }
}
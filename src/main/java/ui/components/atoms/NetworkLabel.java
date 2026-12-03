package ui.components.atoms;

import game.electricalNetwork.ElectricalNetwork;
import game.utils.observer.Observer;
import javafx.scene.control.Label;

public class NetworkLabel extends Label implements Observer<Integer> {
    public NetworkLabel(ElectricalNetwork network) {
        network.addObserver(this);
    }

    @Override
    public void notify(Integer data) {
        this.setText("Network Power:" + " *".repeat(Math.max(0, data)));
    }
}

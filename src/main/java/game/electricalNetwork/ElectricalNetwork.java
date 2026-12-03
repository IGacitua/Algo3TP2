package game.electricalNetwork;

import game.utils.observer.Observable;

public class ElectricalNetwork extends Observable<Integer> {
    private int power;

    public ElectricalNetwork(int startingPower) {
        setPower(startingPower);
    }

    public int getPower() {
        return power;
    }

    public void setPower(int value) {
        power = value;
        if (power < 0) {
            power = 0;
        }

        notifyObservers(power);
    }

    public void modifyPower(int amount) {
        setPower(getPower() + amount);
    }
}

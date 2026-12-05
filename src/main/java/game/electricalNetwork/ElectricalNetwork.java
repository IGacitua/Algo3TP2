package game.electricalNetwork;

import game.utils.observer.Observable;

public class ElectricalNetwork extends Observable<Integer> {
    private final int maximumPower;
    private int power;

    public ElectricalNetwork(int maximumPower) {
        this.maximumPower = maximumPower;
        setPower(maximumPower);
    }

    public int getPower() {
        return power;
    }

    public void setPower(int value) {
        power = value;
        if (power < 0) {
            power = 0;
        }
        if (power > maximumPower) {
            power = maximumPower;
        }

        notifyObservers(power);
    }

    public int getMaximumPower() {
        return maximumPower;
    }

    public void modifyPower(int amount) {
        setPower(getPower() + amount);
    }
}

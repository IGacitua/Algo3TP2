package game.units;

import game.utils.observer.Observable;

public class Health extends Observable<Integer> {
    private final int maximum;
    private int current;

    public Health(int maximum) {
        if (maximum <= 0) {
            throw new IllegalArgumentException("Maximum health must be positive");
        }

        this.current = maximum;
        this.maximum = maximum;
    }

    public int getMaximum() {
        return maximum;
    }

    public int getValue() {
        return current;
    }

    public void setValue(int amount) {
        if (amount < 0 || amount > maximum) {
            throw new IllegalArgumentException("Health value must be between 0 and maximum health");
        }
        current = amount;
        notifyObservers(current);
    }

    public boolean isDamaged() {
        return maximum > current;
    }

    public boolean isAlive() {
        return current > 0;
    }

    public void receiveDamage(int amount) {
        setValue(Math.max(0, getValue() - amount));
    }

    public void kill() {
        setValue(0);
    }
}



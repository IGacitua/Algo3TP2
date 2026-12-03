package game.utils.observer;

import java.util.ArrayList;
import java.util.Collection;

public class Observable<T> {
    private final Collection<Observer<T>> observers = new ArrayList<>();

    public final void addObserver(Observer<T> observer) {
        observers.add(observer);
    }

    protected final void notifyObservers(T data) {
        for (Observer<T> observer : observers) {
            observer.notify(data);
        }
    }
}

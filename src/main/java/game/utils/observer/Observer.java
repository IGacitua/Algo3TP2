package game.utils.observer;

public interface Observer<T> {
    void notify(T data);
}

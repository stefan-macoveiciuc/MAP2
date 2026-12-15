package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import java.util.Map;

public interface IDictionary<K, V> {

    V lookup(K key) throws ADTException;

    boolean isDefined(K key);

    void put(K key, V value);

    void update(K key, V value) throws ADTException;

    void remove(K key) throws ADTException;

    Map<K, V> toMap();

    IDictionary<K, V> copy();

    default boolean containsKey(K key) {
        return isDefined(key);
    }

    default V get(K key) throws ADTException {
        return lookup(key);
    }
}
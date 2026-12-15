
package interpreter.model.adt;

import java.util.ArrayList;
import java.util.List;

public class MyList<T> implements IList<T> {

    private final List<T> list;

    public MyList() {
        list = new ArrayList<>();
    }

    @Override
    public synchronized void add(T value) {
        list.add(value);
    }

    @Override
    public synchronized T get(int index) {
        return list.get(index);
    }

    @Override
    public synchronized int size() {
        return list.size();
    }

    @Override
    public synchronized List<T> toList() {
        return List.copyOf(list);
    }

    @Override
    public synchronized String toString() {
        return list.toString();
    }
}

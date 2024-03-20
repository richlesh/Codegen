package org.pureprogrammer;

import java.util.ArrayList;
import java.util.List;

abstract public class Tuple {
    abstract public Object[] toArray();

    @Override
    public String toString() {
        List<String> list = new ArrayList<String>();
        for (Object o : toArray()) {
            list.add(Utils.elementFormatter(o));
        }
        String listStr = String.join(", ", list);
        return "<" + listStr + ">";
    }
    
    public static class T2<T, U> extends Tuple {
        private T a;
        private U b;
        public T2(T t, U u) {
            a = t;
            b = u;
        }
        public T first() { return a; }
        public U second() { return b; }

        @Override
        public Object[] toArray() { return new Object[]{a, b}; }
    }

    public static class T3<T, U, V> extends Tuple {
        private T a;
        private U b;
        private V c;
        public T3(T t, U u, V v) {
            a = t;
            b = u;
            c = v;
        }
        public T first() { return a; }
        public U second() { return b; }
        public V third() { return c; }

        @Override
        public Object[] toArray() { return new Object[]{a, b, c}; }
    }

    public static class T4<T, U, V, W> extends Tuple {
        private T a;
        private U b;
        private V c;
        private W d;
        public T4(T t, U u, V v, W w) {
            a = t;
            b = u;
            c = v;
            d = w;
        }
        public T first() { return a; }
        public U second() { return b; }
        public V third() { return c; }
        public W fourth() { return d; }

        @Override
        public Object[] toArray() { return new Object[]{a, b, c, d}; }
    }

    public static class T5<T, U, V, W, X> extends Tuple {
        private T a;
        private U b;
        private V c;
        private W d;
        private X e;
        public T5(T t, U u, V v, W w, X x) {
            a = t;
            b = u;
            c = v;
            d = w;
            e = x;
        }
        public T first() { return a; }
        public U second() { return b; }
        public V third() { return c; }
        public W fourth() { return d; }
        public X fifth() { return e; }

        @Override
        public Object[] toArray() { return new Object[]{a, b, c, d, e}; }
    }

    public static <T, U> T2<T, U> makeTuple(T t, U u) {
        return new T2<T, U>(t, u);
    }
    
    public static <T, U, V> T3<T, U, V> makeTuple(T t, U u, V v) {
        return new T3<T, U, V>(t, u, v);
    }
    
    public static <T, U, V, W> T4<T, U, V, W> makeTuple(T t, U u, V v, W w) {
        return new T4<T, U, V, W>(t, u, v, w);
    }
    
    public static <T, U, V, W, X> T5<T, U, V, W, X> makeTuple(T t, U u, V v, W w, X x) {
        return new T5<T, U, V, W, X>(t, u, v, w, x);
    }
}

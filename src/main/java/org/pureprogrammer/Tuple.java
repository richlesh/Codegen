package org.pureprogrammer;

import java.util.ArrayList;
import java.util.List;

public class Tuple {
    public Object[] toArray() { return new Object[0]; }

    @Override
    public String toString() {
        List list = new ArrayList();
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
        }
        public T first() { return a; }
        public U second() { return b; }
        public V third() { return c; }
        public W fourth() { return d; }

        @Override
        public Object[] toArray() { return new Object[]{a, b, c}; }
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
    
    public static void main(String[] args) {
        Tuple.T2 t2 = Tuple.makeTuple("Hello", 326);
        System.out.println(t2.first());
        System.out.println(t2.second());
        System.out.println(t2.toString());
        
        Tuple.T3 t3 = Tuple.makeTuple(1, 4, 9);
        System.out.println(t3.first());
        System.out.println(t3.second());
        System.out.println(t3.third());
        System.out.println(t3.toString());
    }

}

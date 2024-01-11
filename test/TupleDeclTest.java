import org.pureprogrammer.Tuple;
import org.pureprogrammer.Utils;

public class TupleDeclTest {
	static Tuple.T3<Integer, Double, String> c = Tuple.makeTuple(1, 3.1415, "hello");
	static Tuple.T3<Integer, Double, String> d = Tuple.makeTuple(1, 3.1415, "hello");

	static class Class1 {
		public Tuple.T3<Integer, Double, String> c = Tuple.makeTuple(1, 3.1415, "hello");
		public Tuple.T3<Integer, Double, String> d = Tuple.makeTuple(326, 1.618, "goodbye");
	}
	public static void main(String[] args) {
		final Tuple.T3<Integer, Double, String> c = Tuple.makeTuple(1, 3.1415, "hello");
		final Tuple.T3<Integer, Double, String> d = Tuple.makeTuple(326, 1.618, "goodbye");
		int a;
		double b;
		String s;
		System.out.println(String.valueOf(c));
		a = c.first();
		b = c.second();
		s = c.third();
		System.out.println(Utils.join("", a, " ", b, " ", s));
		System.out.println(d);
		a = d.first();
		b = d.second();
		s = d.third();
		System.out.println(Utils.join("", a, " ", b, " ", s));
	}
}

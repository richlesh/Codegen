import org.pureprogrammer.Tuple;
import org.pureprogrammer.Utils;

public class TupleDeclTest {
	static final Tuple.T3<Integer, Double, String> SC = Tuple.makeTuple(1, 3.1415, "hello");
	static final Tuple.T3<Integer, Double, String> SD = Tuple.makeTuple(326, 1.618, "goodbye");

	static class Class1 {
		private Tuple.T3<Integer, Double, String> c;
		private Tuple.T3<Integer, Double, String> d;
		public Class1() {
			c = Tuple.makeTuple(1, 3.1415, "hello");
			d = Tuple.makeTuple(326, 1.618, "goodbye");
		}
	}
	public static void main(String[] args) {
		final Tuple.T3<Integer, Double, String> c = SC;
		final Tuple.T3<Integer, Double, String> d = Tuple.makeTuple(326, 1.618, "goodbye");
		int a;
		double b;
		String s;
		System.out.println(Utils.tupleToString(c));
		a = c.first();
		b = c.second();
		s = c.third();
		System.out.println(Utils.join("", a, " ", b, " ", s));
		System.out.println(Utils.tupleToString(d));
		a = d.first();
		b = d.second();
		s = d.third();
		System.out.println(Utils.join("", a, " ", b, " ", s));
	}
}

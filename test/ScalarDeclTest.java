import org.pureprogrammer.Utils;

public class ScalarDeclTest {
	static final int i = 32;
	static final int j = -64;
	static final int k = 60 * 60 * 24;
	static final int m = 326 / 2;
	static class Class1 {
		public static int pi = 3;
		public static byte s = 40;
		public static short t = 326;
		public static long u = 3261963;
	}
	public static void main(String[] args) {
		final double f = 32.0;
		final double g = 0.0;
		final double h = -128.0;
		System.out.println(Utils.join("", Class1.s, " ", Class1.t, " ", Class1.u));
		System.out.println(Utils.join("", i, " ", j, " ", k, " ", m));
		System.out.println(Utils.join("", f, " ", g, " ", h, " ", Class1.pi));
	}
}

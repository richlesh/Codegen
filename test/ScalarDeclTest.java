import org.pureprogrammer.Utils;

public class ScalarDeclTest {
	static int i = 32, j = -64, k;
	static class Class1 {
		public static final String s = "";
		public static final String t = "hello";
		public static final String u = "bye";
	}
	public static void main(String[] args) {
		final double f = 32.0, g = 0, h = -128.0;
		System.out.println(Utils.join("", f, " ", g, " ", h));
	}
}

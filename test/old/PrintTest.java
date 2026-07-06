import org.pureprogrammer.Utils;

public class PrintTest {
	static final int i = 32;
	static final int j = -64;
	public static void main(String[] args) {
		final boolean b = true;
		final boolean B = false;
		final double f = 32.0;
		final double h = -128.0;
		final String s = "Hello";
		System.out.println(Utils.join("", (b ? "TRUE" : "FALSE"), " ", (B ? "TRUE" : "FALSE")));
		System.out.print(Utils.join("", i, " ", j));
		System.out.println(Utils.join("", f, " ", h));
		System.out.println(s);
		System.out.print(Utils.join("", i, " ", s, " ", f));
		System.out.println();
		System.out.print(Utils.join("", s, " ", h, " ", j));
		System.out.println();
		System.out.println(Utils.join("", i, " ", j, " ", "Goodbye"));
		System.out.println(Utils.join("", "Goodbye", " ", h, " ", f));
	}
}

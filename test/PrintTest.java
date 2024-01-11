import org.pureprogrammer.Utils;

public class PrintTest {
	static int i = 32, j = -64;
	public static void main(String[] args) {
		final double f = 32.0, h = -128.0;
		final String s = "Hello";
		System.out.print(Utils.join("", i, j));
		System.out.println(Utils.join("", f, h));
		System.out.println(s);
		System.out.print(Utils.join("", i, s, f));
		System.out.println();
		System.out.print(Utils.join("", s, h, j));
		System.out.println();
		i = 64;
		j = 128;
		System.out.println(Utils.join("", i, j, "Goodbye"));
		System.out.println(Utils.join("", "Goodbye", h, f));
	}
}

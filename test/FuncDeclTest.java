import org.pureprogrammer.Utils;

public class FuncDeclTest {
	static int Func1(int a, boolean b) {
		return b ? a : 0;
	}
	static String Func2(String s) {
		return Utils.join("", s, "!");
	}
	public static void main(String[] args) {
		int a = Func1(326, true);
		System.out.println(a);
		a = Func1(326, false);
		System.out.println(a);
		final String s = "Hello";
		final String s2 = Func2(s);
		final String s3 = Func2("Goodbye");
		System.out.println(s2);
		System.out.println(s3);
	}
}

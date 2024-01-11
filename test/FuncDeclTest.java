public class FuncDeclTest {
	static int Func1(int a, boolean b) {
		return b ? a : 0;
	}
	public static void main(String[] args) {
		int a = Func1(326, true);
		a = Func1(326, false);
		System.out.println(a);
	}
}

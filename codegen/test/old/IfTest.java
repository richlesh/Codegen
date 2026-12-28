public class IfTest {
	static void Func1(double f) {
		if (f < 64.0) {
			System.out.println("Less");
		}
		if (f < 64.0) {
			System.out.println("Less");
		} else {
			System.out.println("Equal or More");
		}
		if (f < 64.0) {
			System.out.println("Less");
		} else if (f > 64.0) {
			System.out.println("More");
		} else {
			System.out.println("Equal");
		}
	}
	public static void main(String[] args) {
		double f = 32.0;
		Func1(f);
		f = 64.0;
		Func1(f);
		f = 65.0;
		Func1(f);
	}
}

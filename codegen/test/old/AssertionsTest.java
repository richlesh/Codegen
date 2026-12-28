public class AssertionsTest {
	static double testfunc(double i) {
		final double j = Math.sqrt(i);
		return j;
	}
	public static void main(String[] args) {
		double i = 3.0;
		i = testfunc(i);
		System.out.println(i);
		assert i > 0.0 : "i > 0.0";
		assert i > 0.0 : "i > 0.0";
		assert i > 0.0 : "i > 0.0";
		assert i > 0.0 : "i > 0.0";
		assert i < 0.0 : "i must be negative!";
	}
}

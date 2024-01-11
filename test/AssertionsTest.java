public class AssertionsTest {
	static double testfunc(double i) {
		assert i >= 0.0 : "Sqrt arg must be non-negative!";
		double j;
		j = Math.sqrt(i);
		assert j >= 0.0 : "Sqrt result must be non-negative!";
		return j;
	}
	public static void main(String[] args) {
		double i = 3.0;
		assert i == 3.0 : "i == 3.0";
		i = testfunc(i);
		assert i <= 3.0 : "i <= 3.0";
		System.out.println(i);
	}
}

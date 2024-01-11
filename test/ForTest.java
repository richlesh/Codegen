public class ForTest {
	public static void main(String[] args) {
		int i = 10;
		for (i = 0; i <= 10; ++i) {
			System.out.println(i);
		}
		for (long j = 0; j < 10; j += 2) {
			System.out.println(j);
		}
		for (double d = 0.0; d < 10.0; ++d) {
			System.out.println(d);
		}
		for (i = 0; i < 10; ++i) {
			if (i == 5) {
				break;
			}
			System.out.println(i);
		}
		for (long j = 10; j > 0; --j) {
			if (i == 5) {
				continue;
			}
			System.out.println(j);
		}
	}
}

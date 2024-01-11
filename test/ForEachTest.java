import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.pureprogrammer.Utils;

public class ForEachTest {
	public static void main(String[] args) {
		final List<Integer> v = Utils.listFromIntegers(new int[]{1, 2, 3, 4});
		final String s = "Hello";
		for (int i : v) {
			System.out.println(i);
		}
		for (int i : v) {
			System.out.println(i);
		}
		for (String c : new Utils.StringCodepointsIterable(s)) {
			System.out.println(c);
		}
	}
}

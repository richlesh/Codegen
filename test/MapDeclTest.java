import java.util.HashMap;
import java.util.Map;
import org.pureprogrammer.Utils;

public class MapDeclTest {
	static Map<String, Integer> a = new HashMap<>();
	static Map<String, Integer> b = new HashMap<>();
	static Map<String, Integer> c = new HashMap<>();
	static Map<String, Integer> d = new HashMap<>();
	static Map<String, Integer> e = new HashMap<>();

	static class Class1 {
		private Map<String, Integer> a = new HashMap<>();
		private Map<String, Integer> b = new HashMap<>();
		private Map<String, Integer> c = new HashMap<>();
		private Map<String, Integer> d = new HashMap<>();
		private Map<String, Integer> e = new HashMap<>();
		public Class1() {
			a = Utils.map(new Object[][] {
				{"a", 1},
				{"b", 2},
				{"c", 3}});
			b = a;
			c = Utils.map(new Object[][] {
				{"a", 1},
				{"b", 5},
				{"c", 9}});
			d = new HashMap<String, Integer>();
			e = new HashMap<String, Integer>();
		}
	}
	public static void main(String[] args) {
		final Map<String, Integer> ma = new HashMap<>();
		final Map<String, Integer> mb = ma;
		final Map<String, Integer> mc = Utils.map(new Object[][] {
			{"a", 1},
			{"b", 2},
			{"c", 3}
		});
		final Map<String, Integer> md = Utils.map(new Object[][] {
			{"a", 1},
			{"b", 5},
			{"c", 9}
		});
		System.out.println(String.valueOf(ma));
		System.out.println(mb);
		System.out.println(mc);
		System.out.println(md);
	}
}

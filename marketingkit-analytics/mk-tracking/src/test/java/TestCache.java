import java.util.concurrent.ConcurrentHashMap;


public class TestCache {
    public static void main(String[] args) {
        try {
            ConcurrentHashMap<String, Object> cache = new ConcurrentHashMap<String, Object>();
            cache.put("test", null);
            Object value = cache.get("test");
            if (value == null) {
                System.out.println("value is null");
            } else {
                System.out.println("value is not null");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

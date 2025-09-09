import java.util.*;
import java.util.stream.Collectors;

public class Main {
    public static final Map<Integer, Integer> sizeToFreq = new HashMap<>();

    public static String generateRoute(String letters, int length) {
        Random random = new Random();
        StringBuilder route = new StringBuilder();
        for (int i = 0; i < length; i++) {
            route.append(letters.charAt(random.nextInt(letters.length())));
        }
        return route.toString();
    }

    public static void main(String[] args) throws InterruptedException {
        Thread threadLogger = new Thread(() -> {
            while (!Thread.interrupted()) {
                synchronized (sizeToFreq){
                    try {
                        sizeToFreq.wait();
                    } catch (InterruptedException e) {}
                    
                    int maxKey = 0;
                    int maxValue = 0;
                    for ( int k: sizeToFreq.keySet() ) {
                        if (sizeToFreq.get(k) > maxValue) {
                            maxKey = k;
                            maxValue = sizeToFreq.get(k);
                        }
                    }
                    System.out.println("Промежуточный итог: Самое частое количество повторений " + maxKey + ", встретилось " + maxValue + " раз.");
                }
            }
        });
        threadLogger.start();


        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            int finalI = i;
            Thread thread = new Thread(() -> {
                String route = generateRoute("RLRFR", 100);
                int count = (int) route.chars().filter( p -> p == 'R' ).count();
                /*System.out.println(count);*/

                synchronized (sizeToFreq) {
                    sizeToFreq.putIfAbsent(count, 0);
                    sizeToFreq.put(count, sizeToFreq.get(count) + 1);
                    if(finalI % 10 == 0) { // не хочу всю тысячу раз делать вывод
                        sizeToFreq.notify();
                    }
                }
            });
            threads.add(thread);
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }
        threadLogger.interrupt();

        int maxKey = 0;
        int maxValue = 0;
        for ( int k: sizeToFreq.keySet() ) {
            if (sizeToFreq.get(k) > maxValue) {
                maxKey = k;
                maxValue = sizeToFreq.get(k);
            }
        }
        System.out.println("Самое частое количество повторений " + maxKey + ", встретилось " + maxValue + " раз.");
        System.out.println("Другие размеры:");
        for ( int k: sizeToFreq.keySet() ) {
            System.out.println(" - " + k + "(" + sizeToFreq.get(k) + " раз)");
        }

    }
}

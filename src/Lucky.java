
import java.util.concurrent.atomic.AtomicInteger;

public class Lucky {

    static final int LIMIT = 999999;

    static AtomicInteger x = new AtomicInteger(0);
    static AtomicInteger count = new AtomicInteger(0);

    static class LuckyThread extends Thread {

        @Override
        public void run() {
            while (true) {

                int previous = x.getAndUpdate(
                        value -> value < LIMIT ? value + 1 : value
                );

                if (previous >= LIMIT) {
                    break;
                }

                int number = previous + 1;

                int left = number % 10
                        + (number / 10) % 10
                        + (number / 100) % 10;

                int right = (number / 1000) % 10
                        + (number / 10000) % 10
                        + (number / 100000) % 10;

                if (left == right) {
                    System.out.println(number);
                    count.incrementAndGet();
                }
            }
        }
    }

    public static void main(String[] args)
            throws InterruptedException {

        Thread t1 = new LuckyThread();
        Thread t2 = new LuckyThread();
        Thread t3 = new LuckyThread();

        t1.start();
        t2.start();
        t3.start();

        t1.join();
        t2.join();
        t3.join();

        System.out.println("Total: " + count.get());
    }
}

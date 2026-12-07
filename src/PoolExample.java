
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class PoolExample {

    public static void main(String[] args)
            throws InterruptedException {

        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                3, 3, 1, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(3)
        );

        executor.setRejectedExecutionHandler((task, pool) -> {
            try {
                if (pool.isShutdown()) {
                    throw new RejectedExecutionException();
                }
                pool.getQueue().put(task);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RejectedExecutionException(e);
            }
        });

        AtomicInteger count = new AtomicInteger(0);
        AtomicInteger inProgress = new AtomicInteger(0);

        for (int i = 0; i < 30; i++) {
            final int number = i;
            Thread.sleep(10);

            System.out.println("creating #" + number);

            executor.submit(() -> {
                int working = inProgress.incrementAndGet();

                System.out.println("start #" + number
                        + ", in progress: " + working);

                try {
                    Thread.sleep(
                            Math.round(1000 + Math.random() * 2000)
                    );
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    working = inProgress.decrementAndGet();

                    System.out.println("end #" + number
                            + ", in progress: " + working
                            + ", done tasks: "
                            + count.incrementAndGet());
                }

                return null;
            });
        }

        executor.shutdown();
        executor.awaitTermination(
                Long.MAX_VALUE, TimeUnit.NANOSECONDS
        );

        System.out.println("Total completed: " + count.get());
    }
}

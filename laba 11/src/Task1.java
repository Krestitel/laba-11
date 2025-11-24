import java.util.Scanner;

public class Task1 {
    private static final Object lock = new Object();
    private static boolean isThread1Turn = true;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Задание 1: Два потока с синхронизацией ===");
        System.out.print("Введите количество итераций: ");
        int iterations = scanner.nextInt();

        Thread thread1 = new Thread(new PrintTask("Поток1", iterations, true));
        Thread thread2 = new Thread(new PrintTask("Поток2", iterations, false));

        System.out.println("\nЗапуск потоков:");
        thread1.start();
        thread2.start();

        try {
            thread1.join();
            thread2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("Программа завершена.");
        scanner.close();
    }

    static class PrintTask implements Runnable {
        private final String threadName;
        private final int iterations;
        private final boolean isFirstThread;

        public PrintTask(String threadName, int iterations, boolean isFirstThread) {
            this.threadName = threadName;
            this.iterations = iterations;
            this.isFirstThread = isFirstThread;
        }

        @Override
        public void run() {
            for (int i = 0; i < iterations; i++) {
                synchronized (lock) {
                    while ((isFirstThread && !isThread1Turn) ||
                            (!isFirstThread && isThread1Turn)) {
                        try {
                            lock.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }

                    System.out.println(threadName);

                    isThread1Turn = !isThread1Turn;
                    lock.notifyAll();
                }
            }
        }
    }
}
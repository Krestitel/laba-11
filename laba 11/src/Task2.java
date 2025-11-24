import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Scanner;

public class Task2 {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Задание 2: GUI с отдельным потоком ===");
        System.out.println("1 - Runnable интерфейс");
        System.out.println("2 - Наследование от Thread");
        System.out.print("Ваш выбор: ");
        int choice = scanner.nextInt();

        if (choice == 1) {
            createGUIWithRunnable();
        } else {
            createGUIWithThread();
        }
        scanner.close();
    }

    private static void createGUIWithRunnable() {
        JFrame frame = new JFrame("Задание 2 - Runnable");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 200);
        frame.setLayout(new FlowLayout());

        JButton blockingButton = new JButton("Заблокировать GUI");
        JButton nonBlockingButton = new JButton("Неблокирующий запуск");
        JLabel statusLabel = new JLabel("Готов");

        blockingButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                statusLabel.setText("GUI заблокирован!");
                // Бесконечный цикл в потоке GUI
                int count = 0;
                while (true) {
                    count++;
                    if (count % 1000000 == 0) {
                        System.out.println("Итерация: " + count);
                    }
                }
            }
        });

        nonBlockingButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                statusLabel.setText("Запущен в отдельном потоке");

                Thread workerThread = new Thread(new Runnable() {
                    @Override
                    public void run() {
                        System.out.println("Поток начал работу");
                        int count = 0;
                        while (!Thread.currentThread().isInterrupted()) {
                            count++;
                            if (count % 1000000 == 0) {
                                System.out.println("Итерация: " + count);
                            }
                        }
                        System.out.println("Поток завершен");
                    }
                });

                workerThread.start();
            }
        });

        frame.add(blockingButton);
        frame.add(nonBlockingButton);
        frame.add(statusLabel);
        frame.setVisible(true);
    }

    private static void createGUIWithThread() {
        JFrame frame = new JFrame("Задание 2 - Thread наследование");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 200);
        frame.setLayout(new FlowLayout());

        JButton startButton = new JButton("Запуск через Thread");
        JLabel statusLabel = new JLabel("Готов");

        class WorkerThread extends Thread {
            private volatile boolean running = true;

            @Override
            public void run() {
                System.out.println("Поток Thread начал работу");
                int count = 0;
                while (running) {
                    count++;
                    if (count % 1000000 == 0) {
                        System.out.println("Итерация: " + count);
                    }
                }
                System.out.println("Поток Thread завершен");
            }

            public void stopWorker() {
                running = false;
            }
        }

        startButton.addActionListener(new ActionListener() {
            private WorkerThread workerThread;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (workerThread == null || !workerThread.isAlive()) {
                    statusLabel.setText("Запущен через Thread");
                    workerThread = new WorkerThread();
                    workerThread.start();
                }
            }
        });

        frame.add(startButton);
        frame.add(statusLabel);
        frame.setVisible(true);
    }
}
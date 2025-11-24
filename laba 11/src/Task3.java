import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Task3 {
    private static WorkerThread workerThread;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                createProgressBarGUI();
            }
        });
    }

    private static void createProgressBarGUI() {
        JFrame frame = new JFrame("Задание 3: ProgressBar с управлением");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 200);
        frame.setLayout(new BorderLayout());

        JProgressBar progressBar = new JProgressBar(0, 1000);
        progressBar.setStringPainted(true);
        progressBar.setValue(0);

        JButton startButton = new JButton("Старт");
        JButton pauseResumeButton = new JButton("Пауза");
        JButton stopButton = new JButton("Стоп");
        JLabel statusLabel = new JLabel("Готов к работе");

        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (workerThread != null && workerThread.isAlive()) {
                    workerThread.interruptWorker();
                }

                workerThread = new WorkerThread(progressBar, statusLabel, pauseResumeButton);
                workerThread.start();
                statusLabel.setText("Выполняется...");
                pauseResumeButton.setText("Пауза");
                pauseResumeButton.setEnabled(true);
                stopButton.setEnabled(true);
            }
        });

        pauseResumeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (workerThread != null && workerThread.isAlive()) {
                    if (workerThread.isPaused()) {
                        workerThread.resumeWorker();
                        pauseResumeButton.setText("Пауза");
                        statusLabel.setText("Выполняется...");
                    } else {
                        workerThread.pauseWorker();
                        pauseResumeButton.setText("Продолжить");
                        statusLabel.setText("На паузе...");
                    }
                }
            }
        });

        stopButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (workerThread != null) {
                    workerThread.interruptWorker();
                    progressBar.setValue(0);
                    statusLabel.setText("Остановлено");
                    pauseResumeButton.setText("Пауза");
                    pauseResumeButton.setEnabled(false);
                    stopButton.setEnabled(false);
                }
            }
        });

        pauseResumeButton.setEnabled(false);
        stopButton.setEnabled(false);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(startButton);
        buttonPanel.add(pauseResumeButton);
        buttonPanel.add(stopButton);

        frame.add(progressBar, BorderLayout.NORTH);
        frame.add(buttonPanel, BorderLayout.CENTER);
        frame.add(statusLabel, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    static class WorkerThread extends Thread {
        private final JProgressBar progressBar;
        private final JLabel statusLabel;
        private final JButton pauseButton;
        private volatile boolean paused = false;
        private volatile boolean running = true;
        private int currentIteration = 0;
        private final Object pauseLock = new Object();

        public WorkerThread(JProgressBar progressBar, JLabel statusLabel, JButton pauseButton) {
            this.progressBar = progressBar;
            this.statusLabel = statusLabel;
            this.pauseButton = pauseButton;
        }

        @Override
        public void run() {
            try {
                for (currentIteration = 0; currentIteration < 1000 && running; currentIteration++) {
                    synchronized (pauseLock) {
                        while (paused && running) {
                            pauseLock.wait();
                        }
                    }

                    if (Thread.interrupted() || !running) {
                        break;
                    }

                    final int iteration = currentIteration;
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            progressBar.setValue(iteration);
                            progressBar.setString(iteration + "/1000 (" + (iteration / 10) + "%)");
                        }
                    });

                    Thread.sleep(20);
                }

                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        if (currentIteration >= 1000) {
                            statusLabel.setText("Завершено!");
                        }
                        pauseButton.setEnabled(false);
                    }
                });

            } catch (InterruptedException e) {
                System.out.println("Поток прерван");
                Thread.currentThread().interrupt();
            }
        }

        public void pauseWorker() {
            paused = true;
        }

        public void resumeWorker() {
            synchronized (pauseLock) {
                paused = false;
                pauseLock.notifyAll();
            }
        }

        public void interruptWorker() {
            running = false;
            resumeWorker();
            interrupt();
        }

        public boolean isPaused() {
            return paused;
        }
    }
}
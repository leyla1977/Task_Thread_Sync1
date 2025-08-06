package ru.netology;

import java.util.*;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    public static final Map<Integer, Integer> sizeToFreq = new HashMap<>();
    public static final Object lock = new Object(); // для wait/notify

    public static void main(String[] args) throws InterruptedException {
        String[] routes = new String[1000];
// Создаём список для хранения потоков
        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < routes.length; i++) {
            routes[i] = generateRoute("RLRFR", 100);
            ;
        }
        // Поток-логгер
        Thread loggerThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                synchronized (lock) {
                    try {
                        lock.wait(); // ждём сигнала
                    } catch (InterruptedException e) {
                        // Поток прерван во время ожидания — перед выходом покажем лидера
                        printLeader();
                        break;
                    }
                }
                printLeader();
            }
            System.out.println("Поток логгера завершён.");
        });

        loggerThread.start();

        // Потоки, считающие количество 'R' и обновляющие мапу
        for (String route : routes) {
            Thread t = new Thread(() -> {
                int countR = 0;
                for (char c : route.toCharArray()) {
                    if (c == 'R') {
                        countR++;
                    }
                }
                // Обновление общей мапы — через synchronized
                synchronized (sizeToFreq) {
                    sizeToFreq.put(countR, sizeToFreq.getOrDefault(countR, 0) + 1);
                }

                // Уведомляем логгер, что мапа обновлена
                synchronized (lock) {
                    lock.notify();
                }
            });
            threads.add(t);   // Добавляем поток в список
            t.start();        // Запускаем поток
        }

        // Ожидаем завершения всех потоков
        for (Thread t : threads) {
            t.join();
        }


        // Завершаем поток логгера
        loggerThread.interrupt();

    }
    private static void printLeader() {
        int maxKey = -1;
        int maxValue = -1;

        synchronized (sizeToFreq) {
            for (Map.Entry<Integer, Integer> entry : sizeToFreq.entrySet()) {
                if (entry.getValue() > maxValue) {
                    maxKey = entry.getKey();
                    maxValue = entry.getValue();
                }
            }
        }

        if (maxKey != -1) {
            System.out.println("Текущий лидер: " + maxKey + " повторений 'R' (встретилось " + maxValue + " раз)");
        }
    }


    public static String generateRoute(String letters, int length) {
        Random random = new Random();
        StringBuilder route = new StringBuilder();
        for (int i = 0; i < length; i++) {
            route.append(letters.charAt(random.nextInt(letters.length())));
        }
        return route.toString();
    }
}
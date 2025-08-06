package ru.netology;

import java.util.*;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    public static final Map<Integer, Integer> sizeToFreq = new HashMap<>();
    public static void main(String[] args) throws InterruptedException {
        String[] routes = new String[1000];
// Создаём список для хранения потоков
        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < routes.length; i++) {
            routes[i] = generateRoute("RLRFR", 100);
            ;
        }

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
            });
            threads.add(t);   // Добавляем поток в список
            t.start();        // Запускаем поток
        }

        // Ожидаем завершения всех потоков
        for (Thread t : threads) {
            t.join();
        }


        // Анализ результатов
        int maxKey = -1;
        int maxValue = -1;

        for (Map.Entry<Integer, Integer> entry : sizeToFreq.entrySet()) {
            if (entry.getValue() > maxValue) {
                maxKey = entry.getKey();
                maxValue = entry.getValue();
            }
        }

        // Вывод результатов
        System.out.println("Самое частое количество повторений " + maxKey + " (встретилось " + maxValue + " раз)");
        System.out.println("Другие размеры:");
        for (Map.Entry<Integer, Integer> entry : sizeToFreq.entrySet()) {
            if (entry.getKey() != maxKey) {
                System.out.println("- " + entry.getKey() + " (" + entry.getValue() + " раз)");
            }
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
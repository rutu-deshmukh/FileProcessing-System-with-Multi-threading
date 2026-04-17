package com.src;
import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ProducerConsumerExample {

    private final BlockingQueue<String> queue = new LinkedBlockingQueue<>(5);

    class Producer implements Runnable {
        public void run() {
            try {
                for (int i = 1; i <= 8; i++) {
                    String file = "file" + i + ".txt";
                    queue.put(file);
                    System.out.println("Produced: " + file);
                    Thread.sleep(100);
                }
                queue.put("END");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    class Consumer implements Runnable {

        private final String name;

        public Consumer(String name) {
            this.name = name;
        }

        public void run() {
            try {
                while (true) {
                    String file = queue.take();

                    if (file.equals("END")) {
                        queue.put("END");
                        break;
                    }

                    System.out.println(name + " processing " + file);
                    Thread.sleep(200);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void runExample() throws InterruptedException {

        Thread p = new Thread(new Producer());

        Thread c1 = new Thread(new Consumer("C1"));
        Thread c2 = new Thread(new Consumer("C2"));

        p.start();
        c1.start();
        c2.start();

        p.join();
        c1.join();
        c2.join();

        System.out.println("Producer-Consumer Done");
    }
}



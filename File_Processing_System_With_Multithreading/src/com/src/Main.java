package com.src;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.println("1. File Processing");
        System.out.println("2. Producer Consumer");

        int choice = sc.nextInt();
        sc.nextLine();

        if (choice == 1) {
            System.out.print("Enter directory path: ");
            String path = sc.nextLine();

            System.out.print("Enter thread count: ");
            int threads = sc.nextInt();

            FileProcessingManager manager = new FileProcessingManager(threads);

            long start = System.currentTimeMillis();

            manager.processDirectory(path);

            long end = System.currentTimeMillis();

            System.out.println("Total Time: " + (end - start) + " ms");

            manager.shutdown();

        } else {
            ProducerConsumerExample pc = new ProducerConsumerExample();
            pc.runExample();
        }

        sc.close();
    }
}



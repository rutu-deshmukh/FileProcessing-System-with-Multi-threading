package com.src;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

public class FileProcessingManager {

    private final ExecutorService threadPool;
    private final BlockingQueue<Path> fileQueue;
    private final List<Future<Map<String, Object>>> futures;

    private final AtomicInteger processedFiles;
    private final AtomicInteger failedFiles;

    private long totalProcessingTime = 0;
    private long totalFilesSize = 0;

    public FileProcessingManager(int threadPoolSize) {
        this.threadPool = Executors.newFixedThreadPool(threadPoolSize);
        this.fileQueue = new LinkedBlockingQueue<>();
        this.futures = new CopyOnWriteArrayList<>();
        this.processedFiles = new AtomicInteger(0);
        this.failedFiles = new AtomicInteger(0);
    }

    public void processDirectory(String directoryPath) throws IOException, InterruptedException {

        List<Path> files = new ArrayList<>();

        try (Stream<Path> paths = Files.walk(Paths.get(directoryPath))) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".txt")
                            || path.toString().endsWith(".csv")
                            || path.toString().endsWith(".log"))
                    .forEach(files::add);
        }

        System.out.println("Found " + files.size() + " files");

        fileQueue.addAll(files);

        startProcessing();
        awaitCompletion();
        generateReport();
    }

    private void startProcessing() {
        while (!fileQueue.isEmpty()) {
            Path file = fileQueue.poll();
            if (file != null) {
                Future<Map<String, Object>> future =
                        threadPool.submit(new FileProcessorTask(file, processedFiles));
                futures.add(future);
            }
        }
    }

    private void awaitCompletion() throws InterruptedException {

        int totalTasks = futures.size();

        while (processedFiles.get() + failedFiles.get() < totalTasks) {
            int done = processedFiles.get() + failedFiles.get();
            double percent = (double) done / totalTasks * 100;

            System.out.printf("Progress: %d/%d (%.1f%%)%n", done, totalTasks, percent);
            Thread.sleep(1000);
        }

        for (Future<Map<String, Object>> future : futures) {
            try {
                Map<String, Object> result = future.get();
                updateStats(result);
            } catch (Exception e) {
                failedFiles.incrementAndGet();
            }
        }
    }

    private void updateStats(Map<String, Object> result) {
        if ("SUCCESS".equals(result.get("status"))) {
            totalProcessingTime += (Long) result.get("processing_time_ms");
            totalFilesSize += (Long) result.get("size_bytes");
        }
    }

    private void generateReport() {
        System.out.println("\n=== REPORT ===");

        System.out.println("Processed: " + processedFiles.get());
        System.out.println("Failed: " + failedFiles.get());

        if (processedFiles.get() > 0) {
            System.out.println("Avg Time: " + (totalProcessingTime / processedFiles.get()) + " ms");
        }

        ThreadPoolExecutor executor = (ThreadPoolExecutor) threadPool;

        System.out.println("Pool Size: " + executor.getPoolSize());
        System.out.println("Completed Tasks: " + executor.getCompletedTaskCount());
    }

    public void shutdown() {
        threadPool.shutdown();
    }
}




package com.src;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicInteger;

	public class FileProcessorTask implements Callable<Map<String, Object>> {

	    private final Path filePath;
	    private final AtomicInteger processedCount;

	    public FileProcessorTask(Path filePath, AtomicInteger processedCount) {
	        this.filePath = filePath;
	        this.processedCount = processedCount;
	    }

	    @Override
	    public Map<String, Object> call() {
	        Map<String, Object> result = new HashMap<>();
	        long startTime = System.currentTimeMillis();

	        try {
	            String fileName = filePath.getFileName().toString();

	            result.put("filename", fileName);
	            result.put("thread", Thread.currentThread().getName());

	            long fileSize = Files.size(filePath);
	            result.put("size_bytes", fileSize);

	            List<String> lines = Files.readAllLines(filePath);
	            result.put("line_count", lines.size());

	            long wordCount = lines.stream()
	                    .flatMap(line -> Arrays.stream(line.split("\\s+")))
	                    .filter(word -> !word.isEmpty())
	                    .count();

	            result.put("word_count", wordCount);

	            Thread.sleep(Math.min(fileSize / 1024, 100));

	            long endTime = System.currentTimeMillis();
	            result.put("processing_time_ms", endTime - startTime);
	            result.put("status", "SUCCESS");

	            int count = processedCount.incrementAndGet();
	            result.put("processed_number", count);

	        } catch (Exception e) {
	            result.put("status", "ERROR");
	            result.put("error", e.getMessage());
	        }

	        return result;
	    }
	}


package com.example.books.batch.controller;

import com.example.books.batch.service.CleanupService;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/batch")
@RequiredArgsConstructor
public class BatchController {

    private final JobLauncher jobLauncher;
    private final Job parallelImportJob;
    private final CleanupService cleanupService;

    @PostMapping("/import")
    public ResponseEntity<Map<String, String>> startImport() {
        Map<String, String> response = new HashMap<>();

        try {
            log.info("Starting parallel batch import job...");

            JobParameters jobParameters =
                    new JobParametersBuilder()
                            .addLong("startTime", System.currentTimeMillis())
                            .toJobParameters();

            var execution = jobLauncher.run(parallelImportJob, jobParameters);

            response.put("status", "success");
            response.put("message", "Batch job started");
            response.put("executionId", String.valueOf(execution.getId()));
            response.put("jobStatus", execution.getStatus().toString());

            log.info("Batch job started with execution ID: {}", execution.getId());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error starting batch job", e);
            response.put("status", "error");
            response.put("message", "Failed to start batch job: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, String>> getStatus() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "ready");
        response.put("message", "Batch service is running");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/cleanup")
    public ResponseEntity<Map<String, String>> cleanup() {
        Map<String, String> response = new HashMap<>();

        try {
            log.info("Starting database cleanup...");
            cleanupService.cleanupDatabase();

            response.put("status", "success");
            response.put("message", "Database cleaned successfully");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error cleaning database", e);
            response.put("status", "error");
            response.put("message", "Failed to clean database: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}

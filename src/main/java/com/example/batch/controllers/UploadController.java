package com.example.batch.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.batch.entity.User;
import com.example.batch.repos.UserRepo;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ResourceUtils;
import org.springframework.web.bind.annotation.PostMapping;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private JobLauncher jobLauncher;
    private Job importUsersJob;

    @PostMapping("/csv")
    public ResponseEntity<?> postMethodName(@RequestParam("file") MultipartFile file) throws Exception {
        // if (file.isEmpty()) {
        //     return ResponseEntity.badRequest().body("File is empty");
        // }
        // // store file in resource directory
        // Path resourceDir = Path.of(ResourceUtils.getFile("classpath:static/uploads").getAbsolutePath());
        // if(!Files.exists(resourceDir)) {
        //     Files.createDirectories(resourceDir);
        // }
        // Path tempFile = resourceDir.resolve(file.getOriginalFilename());
        // file.transferTo(tempFile.toFile());

        // start job
        jobLauncher.run(importUsersJob, new JobParametersBuilder()
                .toJobParameters());

        return ResponseEntity.ok("File uploaded successfully: " + file.getOriginalFilename());
    }
    
}

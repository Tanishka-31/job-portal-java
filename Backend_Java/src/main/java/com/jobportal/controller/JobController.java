package com.jobportal.controller;

import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
public class JobController {

    // Isme saari jobs save hongi
    static List<String> jobs = new ArrayList<>();

    @GetMapping("/addJob")
    public String addJob(
            @RequestParam String title,
            @RequestParam String company,
            @RequestParam String location,
            @RequestParam(required = false, defaultValue = "N/A") String salary,
            @RequestParam(required = false, defaultValue = "N/A") String type,
            @RequestParam(required = false, defaultValue = "N/A") String experience,
            @RequestParam(required = false, defaultValue = "No") String remote,
            @RequestParam(required = false, defaultValue = "No Description") String description,
            @RequestParam(required = false, defaultValue = "N/A") String posted) {

        // Swing UI in 8 columns ko table me expect karta hai (title|company|location|salary|type|experience|remote|posted)
        String job = title + " | " + company + " | " + location + " | " + salary + " | " + type + " | " + experience + " | " + remote + " | " + posted;
        
        jobs.add(job);

        System.out.println("ADDED: " + job); // debug
        return "Job Added";
    }

    @GetMapping("/jobs")
    public List<String> getJobs() {
        return jobs;
    }
}
package com.jobportal.controller;

import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
public class JobController {

    static List<String> jobs = new ArrayList<>();

    @GetMapping("/addJob")
    public String addJob(@RequestParam String title,
                         @RequestParam String company,
                         @RequestParam String location) {

        String job = title + " | " + company + " | " + location;
        jobs.add(job);

        System.out.println("ADDED: " + job); // debug
        return "Job Added";
    }

    @GetMapping("/jobs")
    public List<String> getJobs() {
        return jobs;
    }
}
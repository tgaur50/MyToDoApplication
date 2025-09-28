package com.spring.projects.MyToDoListApp.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Public-APIs", description = "These are teh API endpoints which do not require JWT token")
@RestController
public class HealthController {
    @GetMapping("health-check")
    @Operation(summary = "Health - check", description = "This function is just checking if " +
            "application is running OK.")
    public String checkHealh(){
        return "OK";
    }
}

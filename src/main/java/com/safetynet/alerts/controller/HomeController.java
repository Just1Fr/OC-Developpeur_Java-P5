package com.safetynet.alerts.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Slf4j
@Controller
@RequestMapping("/")
public class HomeController {
    @GetMapping
    public String redirectToSwagger() {
        log.debug("GET /");
        log.info("Redirect root to Swagger UI");
        return "redirect:/swagger-ui/index.html";
    }
}

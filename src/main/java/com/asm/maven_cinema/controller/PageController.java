package com.asm.maven_cinema.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/about")
    public String about() {
        return "customer/about";
    }

    @GetMapping("/cinemas")
    public String cinemas() {
        return "customer/cinemas";
    }
}
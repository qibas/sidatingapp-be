package io.qibas.sidating_app_be.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * A simple controller to demonstrate Spring Boot MVC basics
 */
@Controller
public class HelloWorldController {

    /**
     * Handles GET requests to the root path
     * @param model the Model to add attributes to
     * @return the view name
     */
    @GetMapping({"/",""})
    public String helloWorld(Model model) {
        model.addAttribute("message", "Hello World from Spring Boot MVC!");
        model.addAttribute("title", "Spring Boot MVC Introduction");
        return "hello";
    }

    @GetMapping({"/{name}"})
    public String helloWithPathParam(Model model, @PathVariable String name ){
        model.addAttribute("message", "Hello, " + name + "! " + "Welcome to Spring Boot MVC!");
        model.addAttribute("title", "Spring Boot MVC Introduction");
        return "hello";
    }
}
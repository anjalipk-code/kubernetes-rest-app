package org.example;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/")
    public String hello() {
        return "Hello and welcome!";
    }

    @GetMapping("/loop")
    public String loop(@RequestParam(defaultValue = "5") int count) {
        StringBuilder result = new StringBuilder();
        for (int i = 1; i <= count; i++) {
            result.append("i = ").append(i).append("\n");
        }
        return result.toString();
    }
}

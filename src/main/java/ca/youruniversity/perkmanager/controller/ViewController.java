package ca.youruniversity.perkmanager.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {
    @GetMapping({"/", "/perks"})
    public String perks() {
        return "perks";
    }
}

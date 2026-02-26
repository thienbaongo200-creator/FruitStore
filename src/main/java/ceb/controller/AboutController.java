package ceb.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AboutController {

    // Trang giới thiệu FruitShop
    @GetMapping("/about")
    public String aboutPage() {
        return "about"; // templates/about.html
    }
}

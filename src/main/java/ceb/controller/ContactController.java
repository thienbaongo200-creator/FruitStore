package ceb.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ContactController {

    // Hiển thị trang liên hệ
    @GetMapping("/contact")
    public String showContactForm(Model model) {
        return "contact"; 
    }

    // Xử lý form liên hệ
    @PostMapping("/contact/send")
    public String handleContactSubmit(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String subject,
            @RequestParam String message,
            Model model) {

        System.out.println("Liên hệ từ: " + name + " - " + email);
        System.out.println("Tiêu đề: " + subject);
        System.out.println("Nội dung: " + message);

        model.addAttribute("successMessage", "Cảm ơn bạn đã liên hệ! Chúng tôi sẽ phản hồi sớm nhất có thể.");
        return "contact";
    }
}

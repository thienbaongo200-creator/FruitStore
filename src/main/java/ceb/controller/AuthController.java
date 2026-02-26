package ceb.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

    // Trang tài khoản chính
    @GetMapping("/auth")
    public String account(Model model, Authentication authentication) {
        Object principal = authentication.getPrincipal();

        if (principal instanceof UserDetails user) {
            // Login bằng DB
            model.addAttribute("id", user.getUsername()); // hoặc MemberId nếu bạn có
            model.addAttribute("email", user.getUsername());
            model.addAttribute("familyName", "");
            model.addAttribute("givenName", "");
            model.addAttribute("name", user.getUsername());
        } else if (principal instanceof DefaultOAuth2User oauth2User) {
            // Login bằng OAuth2
            model.addAttribute("id", oauth2User.getAttribute("sub"));
            model.addAttribute("email", oauth2User.getAttribute("email"));
            model.addAttribute("familyName", oauth2User.getAttribute("family_name"));
            model.addAttribute("givenName", oauth2User.getAttribute("given_name"));
            model.addAttribute("name", oauth2User.getAttribute("name"));
        }

        return "auth/index";
    }

    // Trang đăng nhập
    @GetMapping("/auth/login")
    public String loginPage() {
        return "auth/login";
    }

    // Trang tài khoản (có thể bỏ nếu trùng với /auth)
    @GetMapping("/auth/index")
    public String indexPage(Model model, Authentication authentication) {
        return account(model, authentication);
    }
    
}

package ceb.controller;

import ceb.model.CategoryRepository;
import ceb.model.Article;
import ceb.model.ArticleRepository;
import ceb.model.WishlistItemRepository;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
  

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Controller
public class HomeController {

    private final CategoryRepository categoryRepository;
    private final ArticleRepository articleRepository;
    private final WishlistItemRepository wishlistRepository;

    public HomeController(CategoryRepository categoryRepository,
                          ArticleRepository articleRepository,
                          WishlistItemRepository wishlistRepository) {
        this.categoryRepository = categoryRepository;
        this.articleRepository = articleRepository;
        this.wishlistRepository = wishlistRepository;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("articles", articleRepository.findAll());
        return "home/index";
    }

    @GetMapping("/details/{id}")
    public String details(@PathVariable("id") Integer id, Model model, jakarta.servlet.http.HttpSession session) {
        try {
            Article article = articleRepository.findById(id);
            model.addAttribute("article", article);
            model.addAttribute("categories", categoryRepository.findAll());

            // Lấy danh sách đã xem từ session một cách an toàn
            List<Article> viewed = new ArrayList<>();
            Object obj = session.getAttribute("viewed");
            if (obj instanceof List<?>) {
                for (Object o : (List<?>) obj) {
                    if (o instanceof Article) {
                        viewed.add((Article) o);
                    }
                }
            }

            // Tránh trùng lặp sản phẩm đang xem
            boolean exists = viewed.stream().anyMatch(a -> a.getArticleId() == id);
            if (!exists) {
                viewed.add(0, article); // thêm vào đầu danh sách
                if (viewed.size() > 6) {
                    viewed = new ArrayList<>(viewed.subList(0, 6)); // giới hạn 6 sản phẩm
                }
                session.setAttribute("viewed", viewed);
            }

            model.addAttribute("viewed", viewed);
            return "home/details";
        } catch (EmptyResultDataAccessException e) {
            throw new IllegalArgumentException("Không tìm thấy sản phẩm với id: " + id);
        }
    }
    
    @GetMapping("/home/category/{id}")
    public String category(@PathVariable("id") int id, Model model) {
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("obj", categoryRepository.findById(id));
        List<Article> list = articleRepository.findByCategoryId((short) id);
        model.addAttribute("list", list == null ? Collections.emptyList() : list);
        return "home/category";
    }

    @GetMapping("/home/search")
    public String search(Model model,
                         @RequestParam("q") String q,
                         @AuthenticationPrincipal OAuth2User user) {
        if (user != null) {
            String memberId = user.getAttribute("sub").toString();
            model.addAttribute("total", wishlistRepository.count(memberId));
        }
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("results", articleRepository.searchArticles(q));
        model.addAttribute("q", q);
        return "home/search";
    }
}

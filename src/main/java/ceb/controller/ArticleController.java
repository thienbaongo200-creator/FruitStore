package ceb.controller;

import ceb.model.Article;
import ceb.model.ArticleRepository;
import ceb.model.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/articles")
@PreAuthorize("hasAuthority('admin')")
public class ArticleController {

    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;

    @Autowired
    public ArticleController(ArticleRepository articleRepository, CategoryRepository categoryRepository) {
        this.articleRepository = articleRepository;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("articles", articleRepository.findAll());
        model.addAttribute("article", new Article());
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/articles";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Article article) {
        articleRepository.save(article);
        return "redirect:/admin/articles";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable int id, Model model) {
        Article article = articleRepository.findById(id);
        if (article == null) {
            return "redirect:/admin/articles/error";
        }
        model.addAttribute("article", article);
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/editarticle";
    }

    @PostMapping("/edit/{id}")
    public String update(@PathVariable int id, @ModelAttribute Article article) {
        articleRepository.update(id, article);
        return "redirect:/admin/articles";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id) {
        articleRepository.delete(id);
        return "redirect:/admin/articles";
    }

    @GetMapping("/error")
    public String error() {
        return "admin/error";
    }
}
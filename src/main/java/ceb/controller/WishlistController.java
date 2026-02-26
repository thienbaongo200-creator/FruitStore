package ceb.controller;

import ceb.model.WishlistItem;
import ceb.model.WishlistItemRepository;
import ceb.model.ArticleRepository; // nếu bạn có repository ở package này
import ceb.model.Article;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/wishlist")
public class WishlistController {

    private final WishlistItemRepository wishlistRepo;
    private final ArticleRepository articleRepo;

    public WishlistController(WishlistItemRepository wishlistRepo, ArticleRepository articleRepo) {
        this.wishlistRepo = wishlistRepo;
        this.articleRepo = articleRepo;
    }

    @GetMapping
    public String index(Model model, @AuthenticationPrincipal OAuth2User user, HttpSession session) {
        List<WishlistItem> items;
        if (user != null) {
            String memberId = user.getAttribute("sub").toString();
            items = wishlistRepo.findByMemberId(memberId);
        } else {
            // session wishlist: lưu Set<Integer> articleIds dưới key "WISHLIST"
            Object obj = session.getAttribute("WISHLIST");
            if (!(obj instanceof Set)) {
                items = Collections.emptyList();
            } else {
                @SuppressWarnings("unchecked")
                Set<Integer> ids = (Set<Integer>) obj;
                if (ids.isEmpty()) items = Collections.emptyList();
                else {
                    List<Article> articles = articleRepo.findByIds(new ArrayList<>(ids));
                    items = articles.stream().map(a -> {
                        WishlistItem wi = new WishlistItem();
                        wi.setArticle(a);
                        wi.setArticleId(a.getArticleId());
                        return wi;
                    }).collect(Collectors.toList());
                }
            }
        }
        model.addAttribute("items", items);
        return "wishlist/index";
    }

    @PostMapping("/add")
    public String add(@RequestParam int articleId,
                      @AuthenticationPrincipal OAuth2User user,
                      HttpSession session,
                      RedirectAttributes ra) {
        if (user != null) {
            String memberId = user.getAttribute("sub").toString();
            wishlistRepo.add(memberId, articleId);
        } else {
            Object obj = session.getAttribute("WISHLIST");
            Set<Integer> set;
            if (obj instanceof Set) {
                @SuppressWarnings("unchecked")
                Set<Integer> raw = (Set<Integer>) obj;
                set = raw;
            } else {
                set = new LinkedHashSet<>();
                session.setAttribute("WISHLIST", set);
            }
            set.add(articleId);
        }
        ra.addFlashAttribute("message", "Đã thêm vào wishlist");
        return "redirect:/wishlist";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam int wishlistItemId,
                         @AuthenticationPrincipal OAuth2User user,
                         HttpSession session,
                         RedirectAttributes ra) {
        if (user != null) {
            wishlistRepo.delete(wishlistItemId);
        } else {
            // với session, wishlistItemId được truyền là articleId
            Object obj = session.getAttribute("WISHLIST");
            if (obj instanceof Set) {
                @SuppressWarnings("unchecked")
                Set<Integer> set = (Set<Integer>) obj;
                set.remove(wishlistItemId);
            }
        }
        ra.addFlashAttribute("message", "Đã xóa khỏi wishlist");
        return "redirect:/wishlist";
    }

    @PostMapping("/clear")
    public String clear(@AuthenticationPrincipal OAuth2User user, HttpSession session, RedirectAttributes ra) {
        if (user != null) {
            String memberId = user.getAttribute("sub").toString();
            wishlistRepo.clear(memberId);
        } else {
            session.removeAttribute("WISHLIST");
        }
        ra.addFlashAttribute("message", "Đã xóa toàn bộ wishlist");
        return "redirect:/wishlist";
    }
}

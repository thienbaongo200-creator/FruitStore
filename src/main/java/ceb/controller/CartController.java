package ceb.controller;

import ceb.model.CartItem;
import ceb.model.CartItemRepository;
import ceb.model.Article;
import ceb.model.ArticleRepository;
import ceb.model.Order;
import ceb.model.OrderDetail;
import ceb.model.OrderRepository;
import ceb.model.Member;
import ceb.model.MemberRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartItemRepository cartRepo;
    private final OrderRepository orderRepo;
    private final ArticleRepository articleRepo;
    private final MemberRepository memberRepo;

    public CartController(CartItemRepository cartRepo,
                          OrderRepository orderRepo,
                          ArticleRepository articleRepo,
                          MemberRepository memberRepo) {
        this.cartRepo = cartRepo;
        this.orderRepo = orderRepo;
        this.articleRepo = articleRepo;
        this.memberRepo = memberRepo;
    }

    /** Hiển thị số lượng sản phẩm trong giỏ hàng ở layout */
    @ModelAttribute
    public void cartcount(Model model, @AuthenticationPrincipal OAuth2User user, HttpSession session) {
        int count = 0;
        if (user != null) {
            String memberId = user.getAttribute("sub");
            count = cartRepo.count(memberId);
        } else {
            Map<Integer, Integer> cart = safeGetSessionCart(session);
            if (cart != null) {
                count = cart.values().stream().mapToInt(Integer::intValue).sum();
            }
        }
        model.addAttribute("cartcount", count);
    }

    /** Trang giỏ hàng */
    @GetMapping
    public String index(Model model, @AuthenticationPrincipal OAuth2User user, HttpSession session) {
        List<CartItem> items = new ArrayList<>();

        if (user != null) {
            String memberId = user.getAttribute("sub");
            items = cartRepo.findByMemberId(memberId);
        } else {
            Map<Integer, Integer> cart = safeGetSessionCart(session);
            if (cart != null && !cart.isEmpty()) {
                List<Article> articles = articleRepo.findByIds(new ArrayList<>(cart.keySet()));
                items = articles.stream().map(a -> {
                    CartItem ci = new CartItem();
                    ci.setArticle(a);
                    ci.setArticleId(a.getArticleId());
                    ci.setQuantity(cart.getOrDefault(a.getArticleId(), 0));
                    return ci;
                }).collect(Collectors.toList());
            }
        }

        BigDecimal total = items.stream()
                .filter(i -> i.getArticle() != null && i.getArticle().getPrice() != null)
                .map(i -> i.getArticle().getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("items", items);
        model.addAttribute("total", total);
        return "cart/index";
    }

    /** Thêm sản phẩm vào giỏ */
    @PostMapping("/add")
    public String add(@RequestParam int articleId,
                      @RequestParam(defaultValue = "1") int quantity,
                      @AuthenticationPrincipal OAuth2User user,
                      HttpSession session,
                      RedirectAttributes ra) {
        if (user != null) {
            String memberId = user.getAttribute("sub");
            cartRepo.addOrUpdate(memberId, articleId, quantity);
        } else {
            Map<Integer, Integer> cart = safeGetSessionCart(session);
            if (cart == null) {
                cart = new LinkedHashMap<>();
                session.setAttribute("CART", cart);
            }
            cart.merge(articleId, quantity, Integer::sum);
        }
        ra.addFlashAttribute("message", "Đã thêm vào giỏ hàng");
        return "redirect:/cart";
    }

    /** Xóa sản phẩm khỏi giỏ */
    @PostMapping("/delete")
    public String delete(@RequestParam int cartItemId,
                         @AuthenticationPrincipal OAuth2User user,
                         HttpSession session,
                         RedirectAttributes ra) {
        if (user != null) {
            cartRepo.delete(cartItemId);
        } else {
            Map<Integer, Integer> cart = safeGetSessionCart(session);
            if (cart != null) cart.remove(cartItemId);
        }
        ra.addFlashAttribute("message", "Đã xóa khỏi giỏ hàng");
        return "redirect:/cart";
    }

    /** Thanh toán */
    @PostMapping("/checkout")
    public String checkout(@AuthenticationPrincipal OAuth2User user,
                           HttpSession session,
                           RedirectAttributes ra,
                           Model model) {
        if (user == null) {
            ra.addFlashAttribute("error", "Bạn cần đăng nhập để thanh toán");
            return "redirect:/auth/login";
        }

        String memberId = user.getAttribute("sub");
        String email = user.getAttribute("email");

        // Nếu chưa có member thì tạo mới
        if (!memberRepo.existsById(memberId)) {
            Member m = new Member();
            m.setMemberId(memberId);
            m.setEmail(email);
            m.setPassword(new byte[0]); // hoặc null nếu không dùng mật khẩu
            m.setRole("Member");
            memberRepo.save(m);
        }

        // Tạo order
        orderRepo.checkout(memberId);
        session.removeAttribute("CART");

        // Lấy order mới nhất để hiển thị
        Order order = orderRepo.findLatestByMemberId(memberId);
        List<OrderDetail> orderItems = orderRepo.findDetailsByOrderId(order.getOrderId());

        model.addAttribute("order", order);
        model.addAttribute("orderItems", orderItems);

        return "order/thankyou";
    }

    /** Lấy giỏ hàng từ session (cho khách chưa đăng nhập) */
    @SuppressWarnings("unchecked")
    private Map<Integer, Integer> safeGetSessionCart(HttpSession session) {
        Object obj = session.getAttribute("CART");
        if (obj instanceof Map<?, ?> raw) {
            Map<Integer, Integer> result = new LinkedHashMap<>();
            for (Map.Entry<?, ?> e : raw.entrySet()) {
                try {
                    int key = Integer.parseInt(e.getKey().toString());
                    int val = Integer.parseInt(e.getValue().toString());
                    result.put(key, val);
                } catch (Exception ignore) {}
            }
            return result;
        }
        return null;
    }
}

package ceb.controller;

import ceb.model.Order;
import ceb.model.OrderRepository;
import ceb.model.OrderDetail;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/order")
public class OrderController {

    private final OrderRepository orderRepo;

    public OrderController(OrderRepository orderRepo) {
        this.orderRepo = orderRepo;
    }

    @GetMapping("/thankyou")
    public String thankyou(Model model, @AuthenticationPrincipal OAuth2User user) {
        String memberId = user.getAttribute("sub").toString();

        // Lấy đơn hàng mới nhất
        Order order = orderRepo.findLatestByMemberId(memberId);
        List<OrderDetail> orderItems = orderRepo.findDetailsByOrderId(order.getOrderId());

        model.addAttribute("order", order);
        model.addAttribute("orderItems", orderItems);

        return "order/thankyou";
    }
    
    @GetMapping("/history")
    public String history(Model model, @AuthenticationPrincipal OAuth2User user) {
        if (user == null) {
            return "redirect:/auth/login";
        }
        String memberId = user.getAttribute("sub");
        List<Order> orders = orderRepo.findByMemberId(memberId);
        model.addAttribute("orders", orders);
        return "order/history"; // trỏ tới file history.html
    }
}

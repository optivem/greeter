package com.mycompany.mygreeter.controllers.web;

import com.mycompany.mygreeter.config.CurrentUserResolver;
import com.mycompany.mygreeter.core.exceptions.NotExistValidationException;
import com.mycompany.mygreeter.core.services.OrderService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class OrderDetailsController {

    private final OrderService orderService;

    public OrderDetailsController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/order-details/{orderNumber}")
    public String orderDetails(@PathVariable String orderNumber, Model model, Authentication authentication) {
        model.addAttribute("orderNumber", orderNumber);
        try {
            var order = orderService.getOrder(orderNumber, CurrentUserResolver.resolve(authentication));
            model.addAttribute("order", order);
        } catch (NotExistValidationException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "order-details";
    }
}

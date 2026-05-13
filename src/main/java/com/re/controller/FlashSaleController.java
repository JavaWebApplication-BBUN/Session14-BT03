package com.re.controller;

import com.re.service.FlashSaleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class FlashSaleController {

    @Autowired
    private FlashSaleService flashSaleService;

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/buy")
    public String buyProduct(@RequestParam Long productId,
                             @RequestParam String customerName,
                             @RequestParam int quantity,
                             Model model) {

        String result = flashSaleService.placeOrder(productId, customerName, quantity);
        model.addAttribute("message", result);
        return "result";
    }
}

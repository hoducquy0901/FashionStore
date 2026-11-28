package com.fashionstore.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.ui.Model;

@Controller
public class CategoryController {

    @GetMapping("/category/{id}")
    public String byCategory(@PathVariable Integer id, Model model) {
        model.addAttribute("activeCategoryId", id);
        return "home";
    }
}

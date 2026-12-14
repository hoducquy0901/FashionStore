package com.fashionstore.controller;

import com.fashionstore.service.AdminReviewService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/reviews")
public class AdminReviewController {
    private final AdminReviewService reviewService;

    public AdminReviewController(AdminReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String status,
                       @RequestParam(defaultValue = "0") Integer rating, Model model) {
        model.addAttribute("reviews", reviewService.search(status, rating));
        model.addAttribute("status", status == null ? "" : status.trim());
        model.addAttribute("rating", rating == null || rating < 0 || rating > 5 ? 0 : rating);
        return "admin/reviews";
    }

    @PostMapping("/{reviewId}/visibility")
    public String toggleVisibility(@PathVariable Integer reviewId, RedirectAttributes redirect) {
        if (reviewService.toggleVisibility(reviewId)) {
            redirect.addFlashAttribute("adminMessage", "Đã cập nhật trạng thái đánh giá.");
        } else {
            redirect.addFlashAttribute("adminError", "Không tìm thấy đánh giá.");
        }
        return "redirect:/admin/reviews";
    }
}

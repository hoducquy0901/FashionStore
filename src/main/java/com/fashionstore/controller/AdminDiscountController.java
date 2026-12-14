package com.fashionstore.controller;

import com.fashionstore.dto.DiscountForm;
import com.fashionstore.entity.Discount;
import com.fashionstore.entity.User;
import com.fashionstore.repository.UserRepository;
import com.fashionstore.service.DiscountService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/discounts")
public class AdminDiscountController {
    private static final Map<String, String> TYPES = Map.of(
            "PERCENTAGE", "Phần trăm (%)", "FIXED_AMOUNT", "Số tiền cố định (₫)");

    private final DiscountService discountService;
    private final UserRepository userRepository;

    public AdminDiscountController(DiscountService discountService, UserRepository userRepository) {
        this.discountService = discountService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword, Model model) {
        model.addAttribute("discounts", discountService.search(keyword));
        model.addAttribute("keyword", keyword);
        model.addAttribute("active", "discounts");
        return "admin/discounts";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        DiscountForm form = new DiscountForm();
        form.setDiscountType("PERCENTAGE");
        prepareForm(model, form);
        return "admin/discount-form";
    }

    @GetMapping("/{id}")
    public String editForm(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        try {
            Discount discount = discountService.findById(id);
            DiscountForm form = new DiscountForm();
            form.setDiscountId(discount.getDiscountId());
            form.setDiscountName(discount.getDiscountName());
            form.setDiscountType(discount.getDiscountType());
            form.setDiscountValue(discount.getDiscountValue());
            form.setMaxDiscountAmount(discount.getMaxDiscountAmount());
            form.setStartDate(discount.getStartDate());
            form.setEndDate(discount.getEndDate());
            form.setStatus(discount.getStatus());
            prepareForm(model, form);
            return "admin/discount-form";
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("adminError", exception.getMessage());
            return "redirect:/admin/discounts";
        }
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") DiscountForm form, BindingResult binding,
                       Principal principal, Model model, RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            prepareForm(model, form);
            return "admin/discount-form";
        }
        if (form.getStartDate() != null && form.getEndDate() != null
                && form.getEndDate().isBefore(form.getStartDate())) {
            binding.rejectValue("endDate", "invalid", "Thời điểm kết thúc phải sau thời điểm bắt đầu");
            prepareForm(model, form);
            return "admin/discount-form";
        }
        try {
            User actor = userRepository.findByEmail(principal.getName())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản quản trị"));
            discountService.save(form, actor.getUserId());
            redirect.addFlashAttribute("adminMessage", "Đã lưu chương trình giảm giá");
            return "redirect:/admin/discounts";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("adminError", exception.getMessage());
            prepareForm(model, form);
            return "admin/discount-form";
        }
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Integer id, Principal principal, RedirectAttributes redirect) {
        try {
            User actor = userRepository.findByEmail(principal.getName())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản quản trị"));
            discountService.toggleStatus(id, actor.getUserId());
            redirect.addFlashAttribute("adminMessage", "Đã cập nhật trạng thái discount");
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("adminError", exception.getMessage());
        }
        return "redirect:/admin/discounts";
    }

    private void prepareForm(Model model, DiscountForm form) {
        model.addAttribute("form", form);
        model.addAttribute("discountTypes", TYPES);
        model.addAttribute("active", "discounts");
    }
}

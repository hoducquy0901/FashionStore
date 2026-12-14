package com.fashionstore.controller;

import com.fashionstore.service.AdminUserService;
import com.fashionstore.service.AdminUserService.UserList;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {
    private final AdminUserService userService;

    public AdminUserController(AdminUserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword, Model model) {
        UserList result = userService.search(keyword);
        model.addAttribute("users", result.users());
        model.addAttribute("roles", result.roles());
        model.addAttribute("roleNames", result.roleNames());
        model.addAttribute("keyword", result.keyword());
        return "admin/users";
    }

    @PostMapping("/{userId}/role")
    public String changeRole(@PathVariable Integer userId, @RequestParam String roleName, Principal principal,
                             RedirectAttributes redirect) {
        try {
            userService.changeRole(userId, roleName, principal == null ? null : principal.getName());
            redirect.addFlashAttribute("adminMessage", "Đã cập nhật quyền người dùng.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("adminError", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/{userId}/status")
    public String toggleStatus(@PathVariable Integer userId, Principal principal, RedirectAttributes redirect) {
        try {
            userService.toggleStatus(userId, principal == null ? null : principal.getName());
            redirect.addFlashAttribute("adminMessage", "Đã cập nhật trạng thái tài khoản.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("adminError", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/{userId}/delete")
    public String deleteCustomer(@PathVariable Integer userId, Principal principal, RedirectAttributes redirect) {
        try {
            userService.deleteCustomer(userId, principal == null ? null : principal.getName());
            redirect.addFlashAttribute("adminMessage", "Đã xóa khách hàng.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("adminError", ex.getMessage());
        }
        return "redirect:/admin/users";
    }
}

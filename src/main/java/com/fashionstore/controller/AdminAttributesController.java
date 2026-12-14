package com.fashionstore.controller;

import com.fashionstore.service.AdminAttributesService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/attributes")
public class AdminAttributesController {
    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;
    private final AdminAttributesService attributesService;

    public AdminAttributesController(AdminAttributesService attributesService) {
        this.attributesService = attributesService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("inventoryLocations", attributesService.inventoryLocations());
        model.addAttribute("inventoryRows", attributesService.inventoryRows());
        model.addAttribute("sizes", attributesService.sizes());
        model.addAttribute("colors", attributesService.colors());
        model.addAttribute("categories", attributesService.categories());
        return "admin/attributes";
    }

    @PostMapping("/inventory-location/assign")
    public String assignInventoryLocation(@RequestParam Integer inventoryId, @RequestParam String location,
                                          RedirectAttributes redirect) {
        return run(redirect, "Đã gán vị trí kho cho dòng tồn kho", () ->
                attributesService.assignInventoryLocation(inventoryId, location));
    }

    @PostMapping("/inventory-location/rename")
    public String renameInventoryLocation(@RequestParam String location, @RequestParam String newLocation,
                                          RedirectAttributes redirect) {
        return run(redirect, "Đã đổi tên vị trí kho", () ->
                attributesService.renameInventoryLocation(location, newLocation));
    }

    @PostMapping("/inventory-location/delete")
    public String deleteInventoryLocation(@RequestParam String location, @RequestParam String moveTo,
                                          RedirectAttributes redirect) {
        return run(redirect, "Đã chuyển hàng sang vị trí nhận và xóa vị trí cũ", () ->
                attributesService.removeInventoryLocation(location, moveTo));
    }

    @PostMapping("/sizes/save")
    public String saveSize(@RequestParam(required = false) Integer id, @RequestParam String name,
                           RedirectAttributes redirect) {
        return run(redirect, id == null ? "Đã thêm kích cỡ" : "Đã cập nhật kích cỡ", () ->
                attributesService.saveSize(id, name));
    }

    @PostMapping("/sizes/{id}/delete")
    public String deleteSize(@PathVariable Integer id, RedirectAttributes redirect) {
        return run(redirect, "Đã xóa kích cỡ", () -> attributesService.deleteSize(id));
    }

    @PostMapping("/colors/save")
    public String saveColor(@RequestParam(required = false) Integer id, @RequestParam String name,
                            @RequestParam(required = false) String hex, RedirectAttributes redirect) {
        return run(redirect, id == null ? "Đã thêm màu sắc" : "Đã cập nhật màu sắc", () ->
                attributesService.saveColor(id, name, hex));
    }

    @PostMapping("/colors/{id}/delete")
    public String deleteColor(@PathVariable Integer id, RedirectAttributes redirect) {
        return run(redirect, "Đã xóa màu sắc", () -> attributesService.deleteColor(id));
    }

    @PostMapping("/categories/save")
    public String saveCategory(@RequestParam(required = false) Integer id,
                               @RequestParam(required = false) Integer parentId,
                               @RequestParam String name,
                               @RequestParam(required = false) String description,
                               @RequestParam(defaultValue = "ACTIVE") String status,
                               RedirectAttributes redirect) {
        return run(redirect, id == null ? "Đã thêm danh mục" : "Đã cập nhật danh mục", () ->
                attributesService.saveCategory(id, parentId, name, description, status));
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Integer id, RedirectAttributes redirect) {
        return run(redirect, "Đã xóa danh mục", () -> attributesService.deleteCategory(id));
    }

    private String run(RedirectAttributes redirect, String success, Runnable action) {
        try {
            action.run();
            redirect.addFlashAttribute("adminMessage", success);
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("adminError", exception.getMessage());
        }
        return "redirect:" + frontendUrl + "/admin/attributes";
    }
}

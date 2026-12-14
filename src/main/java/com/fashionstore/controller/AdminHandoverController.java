package com.fashionstore.controller;

import com.fashionstore.exception.OrderException;
import com.fashionstore.repository.UserRepository;
import com.fashionstore.service.HandoverExcelService;
import com.fashionstore.service.HandoverService;
import java.security.Principal;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/handover")
public class AdminHandoverController {
    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    private static final MediaType XLSX_MEDIA_TYPE = MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final HandoverService handoverService;
    private final HandoverExcelService excelService;
    private final UserRepository userRepository;

    public AdminHandoverController(HandoverService handoverService, HandoverExcelService excelService,
            UserRepository userRepository) {
        this.handoverService = handoverService;
        this.excelService = excelService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String page(Model model) {
        var page = handoverService.getToday();
        model.addAttribute("handoverPage", page);
        model.addAttribute("handoverDate", page.getDate());
        return "admin/handover";
    }

    @PostMapping("/scan")
    public String scan(@RequestParam String orderCode, Principal principal, RedirectAttributes redirect) {
        try {
            var result = handoverService.scanOrder(orderCode, actorId(principal));
            redirect.addFlashAttribute("handoverMessage", "Đã thêm đơn " + result.getOrderCode() + " vào đợt "
                    + result.getBatchCode() + " (" + result.getBatchPosition() + "/"
                    + HandoverService.MAX_ORDERS_PER_BATCH + ")");
        } catch (OrderException e) {
            redirect.addFlashAttribute("handoverError", e.getMessage());
        }
        return "redirect:" + frontendUrl + "/admin/handover";
    }

    @PostMapping("/complete")
    public String complete(Principal principal, RedirectAttributes redirect) {
        try {
            var result = handoverService.completeCurrentBatch(actorId(principal));
            redirect.addFlashAttribute("handoverMessage", "Đã hoàn thành đợt " + result.getBatchCode()
                    + " với " + result.getOrderCount() + " đơn. Đợt tiếp theo: " + result.getNextBatchCode());
        } catch (OrderException e) {
            redirect.addFlashAttribute("handoverError", e.getMessage());
        }
        return "redirect:" + frontendUrl + "/admin/handover";
    }

    @GetMapping("/export")
    public ResponseEntity<ByteArrayResource> export(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate selectedDate = date == null ? LocalDate.now() : date;
        byte[] workbook = excelService.create(selectedDate, handoverService.getBatches(selectedDate));
        String filename = "bien-ban-ban-giao-" + selectedDate + ".xlsx";
        return ResponseEntity.ok()
                .contentType(XLSX_MEDIA_TYPE)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(filename).build().toString())
                .body(new ByteArrayResource(workbook));
    }

    private Integer actorId(Principal principal) {
        return userRepository.findByEmail(principal.getName().trim().toLowerCase())
                .map(user -> user.getUserId())
                .orElseThrow(() -> new OrderException("Không tìm thấy tài khoản quản trị"));
    }
}

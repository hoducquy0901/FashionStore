package com.fashionstore.controller;

import com.fashionstore.dto.RegisterRequest;
import com.fashionstore.exception.EmailAlreadyExistsException;
import com.fashionstore.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;
import java.time.Instant;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        model.addAttribute("otpSent", false);
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerRequest") RegisterRequest req,
                           BindingResult result, RedirectAttributes redirect, HttpSession session, Model model) {
        model.addAttribute("otpSent", false);

        if (req.getPassword() != null && !req.getPassword().equals(req.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Mật khẩu xác nhận không khớp");
        }
        if (result.hasErrors()) {
            model.addAttribute("otpSent", false);
            return "register";
        }
        try {
            String email = req.getEmail().trim().toLowerCase();
            if (authServiceEmailExists(email)) {
                result.rejectValue("email", "exists", "Email này đã được sử dụng");
                return "register";
            }
            String otp = authService.sendRegistrationOtp(email);
            session.setAttribute("registrationOtp", otp);
            session.setAttribute("registrationOtpEmail", email);
            session.setAttribute("registrationOtpExpiry", Instant.now().plusSeconds(600));
            session.setAttribute("pendingRegistration", req);
            model.addAttribute("otpSent", true);
            model.addAttribute("otpEmail", email);
            model.addAttribute("registerRequest", req);
            return "register";
        } catch (EmailAlreadyExistsException e) {
            result.rejectValue("email", "exists", e.getMessage());
            return "register";
        } catch (IllegalStateException | org.springframework.mail.MailException e) {
            result.reject("mail", "Không gửi được OTP. Kiểm tra cấu hình email và thử lại.");
            return "register";
        }
    }

    private boolean authServiceEmailExists(String email) {
        return authService.emailExists(email);
    }

    @PostMapping("/register/verify")
    public String verifyRegistration(@RequestParam String otp, HttpSession session, RedirectAttributes redirect, Model model) {
        Object saved = session.getAttribute("registrationOtp");
        Object expiry = session.getAttribute("registrationOtpExpiry");
        Object pending = session.getAttribute("pendingRegistration");
        if (!(saved instanceof String) || !(expiry instanceof Instant expiresAt)
                || !(pending instanceof RegisterRequest request) || Instant.now().isAfter(expiresAt)) {
            clearPendingRegistration(session);
            model.addAttribute("registerRequest", new RegisterRequest());
            model.addAttribute("otpSent", false);
            model.addAttribute("error", "Mã OTP đã hết hạn. Vui lòng đăng ký lại để nhận mã mới.");
            return "register";
        }
        if (!((String) saved).equals(otp == null ? "" : otp.trim())) {
            model.addAttribute("registerRequest", request);
            model.addAttribute("otpSent", true);
            model.addAttribute("otpEmail", session.getAttribute("registrationOtpEmail"));
            model.addAttribute("otpError", "Mã OTP không chính xác.");
            return "register";
        }
        try {
            authService.register(request);
        } catch (EmailAlreadyExistsException e) {
            clearPendingRegistration(session);
            model.addAttribute("registerRequest", new RegisterRequest());
            model.addAttribute("otpSent", false);
            model.addAttribute("error", e.getMessage());
            return "register";
        }
        clearPendingRegistration(session);
        redirect.addFlashAttribute("success", "Đăng ký thành công! Hãy đăng nhập.");
        return "redirect:/login";
    }

    private void clearPendingRegistration(HttpSession session) {
        session.removeAttribute("registrationOtp");
        session.removeAttribute("registrationOtpEmail");
        session.removeAttribute("registrationOtpExpiry");
        session.removeAttribute("pendingRegistration");
    }
}

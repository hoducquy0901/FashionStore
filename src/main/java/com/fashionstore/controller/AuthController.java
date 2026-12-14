package com.fashionstore.controller;

import com.fashionstore.dto.RegisterRequest;
import com.fashionstore.dto.PasswordResetForm;
import com.fashionstore.dto.PasswordResetRequest;
import com.fashionstore.exception.EmailAlreadyExistsException;
import com.fashionstore.service.AuthService;
import com.fashionstore.service.PasswordResetService;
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
    private final PasswordResetService passwordResetService;

    public AuthController(AuthService authService, PasswordResetService passwordResetService) {
        this.authService = authService;
        this.passwordResetService = passwordResetService;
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

    @GetMapping("/forgot-password")
    public String forgotPasswordPage(Model model) {
        model.addAttribute("passwordResetRequest", new PasswordResetRequest());
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String requestPasswordReset(@Valid @ModelAttribute("passwordResetRequest") PasswordResetRequest request,
                                       BindingResult result, HttpSession session, Model model) {
        if (result.hasErrors()) return "forgot-password";
        String email = request.getEmail().trim().toLowerCase();
        session.removeAttribute("passwordResetTokenId");
        session.setAttribute("passwordResetEmail", email);
        session.removeAttribute("passwordResetAttempts");
        try {
            passwordResetService.sendOtp(email);
            return "redirect:/forgot-password/verify";
        } catch (IllegalStateException | org.springframework.mail.MailException ex) {
            model.addAttribute("mailError", "Chưa gửi được OTP. Vui lòng thử lại sau hoặc liên hệ cửa hàng.");
            return "forgot-password";
        }
    }

    @GetMapping("/forgot-password/verify")
    public String verifyPasswordOtpPage(HttpSession session, Model model) {
        if (session.getAttribute("passwordResetEmail") == null) return "redirect:/forgot-password";
        model.addAttribute("otpEmail", session.getAttribute("passwordResetEmail"));
        return "verify-password-otp";
    }

    @PostMapping("/forgot-password/verify")
    public String verifyPasswordOtp(@RequestParam String otp, HttpSession session, Model model) {
        String email = (String) session.getAttribute("passwordResetEmail");
        if (email == null) return "redirect:/forgot-password";
        Object savedAttempts = session.getAttribute("passwordResetAttempts");
        int attempts = savedAttempts instanceof Integer count ? count : 0;
        if (attempts >= 5) {
            session.removeAttribute("passwordResetEmail");
            session.removeAttribute("passwordResetAttempts");
            return "redirect:/forgot-password?expired";
        }
        var tokenId = passwordResetService.verifyOtp(email, otp);
        if (tokenId.isEmpty()) {
            session.setAttribute("passwordResetAttempts", attempts + 1);
            model.addAttribute("otpEmail", email);
            model.addAttribute("otpError", "Mã OTP không chính xác hoặc đã hết hạn.");
            return "verify-password-otp";
        }
        session.setAttribute("passwordResetTokenId", tokenId.get());
        session.removeAttribute("passwordResetEmail");
        session.removeAttribute("passwordResetAttempts");
        return "redirect:/forgot-password/reset";
    }

    @GetMapping("/forgot-password/reset")
    public String resetPasswordPage(HttpSession session, Model model) {
        if (session.getAttribute("passwordResetTokenId") == null) return "redirect:/forgot-password";
        model.addAttribute("passwordResetForm", new PasswordResetForm());
        return "reset-password";
    }

    @PostMapping("/forgot-password/reset")
    public String resetPassword(@Valid @ModelAttribute("passwordResetForm") PasswordResetForm form,
                                BindingResult result, HttpSession session, Model model, RedirectAttributes redirect) {
        Object savedTokenId = session.getAttribute("passwordResetTokenId");
        if (!(savedTokenId instanceof Long tokenId)) return "redirect:/forgot-password";
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Mật khẩu xác nhận không khớp");
        }
        if (result.hasErrors()) return "reset-password";
        if (!passwordResetService.updatePassword(tokenId, form.getPassword())) {
            session.removeAttribute("passwordResetTokenId");
            redirect.addFlashAttribute("resetError", "Mã xác nhận đã hết hạn. Vui lòng yêu cầu OTP mới.");
            return "redirect:/forgot-password";
        }
        session.removeAttribute("passwordResetTokenId");
        redirect.addFlashAttribute("success", "Đổi mật khẩu thành công. Hãy đăng nhập bằng mật khẩu mới.");
        return "redirect:/login";
    }
}

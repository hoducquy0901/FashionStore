package com.fashionstore.api;

import com.fashionstore.dto.RegisterRequest;
import com.fashionstore.entity.User;
import com.fashionstore.exception.EmailAlreadyExistsException;
import com.fashionstore.repository.UserRepository;
import com.fashionstore.service.AuthService;
import com.fashionstore.service.CartService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {
    private final AuthService authService; private final UserRepository users; private final CartService carts;
    public AuthApiController(AuthService authService, UserRepository users, CartService carts) {
        this.authService = authService; this.users = users; this.carts = carts;
    }
    @GetMapping("/me")
    public ApiDtos.Me me(Authentication auth) {
        if (auth == null || auth instanceof AnonymousAuthenticationToken || !auth.isAuthenticated()) return new ApiDtos.Me(false, null, null, false, false, 0);
        String email = auth.getName();
        String fullName = users.findByEmail(email).map(User::getFullName).orElse(email);
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        boolean staff = auth.getAuthorities().stream().anyMatch(a -> "ROLE_STAFF".equals(a.getAuthority()));
        return new ApiDtos.Me(true, email, fullName, admin, staff, carts.countItems(email));
    }
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req, BindingResult result, HttpSession session) {
        Map<String,String> errors = errors(result);
        if (req.getPassword() != null && !req.getPassword().equals(req.getConfirmPassword())) errors.put("confirmPassword", "Mật khẩu xác nhận không khớp");
        if (!errors.isEmpty()) return ResponseEntity.badRequest().body(Map.of("message", "Dữ liệu không hợp lệ", "errors", errors));
        String email = req.getEmail().trim().toLowerCase();
        if (authService.emailExists(email)) return ResponseEntity.status(409).body(Map.of("message", "Email này đã được sử dụng", "errors", Map.of("email", "Email này đã được sử dụng")));
        try {
            String otp = authService.sendRegistrationOtp(email);
            session.setAttribute("registrationOtp", otp);
            session.setAttribute("registrationOtpEmail", email);
            session.setAttribute("registrationOtpExpiry", Instant.now().plusSeconds(600));
            session.setAttribute("pendingRegistration", req);
            return ResponseEntity.ok(Map.of("otpRequired", true, "email", email, "message", "Mã xác thực đã được gửi đến email của bạn"));
        } catch (IllegalStateException | MailException e) {
            return ResponseEntity.status(503).body(Map.of("message", "Không gửi được OTP. Kiểm tra cấu hình email và thử lại."));
        }
    }
    @PostMapping("/register/verify")
    public ResponseEntity<?> verify(@RequestBody OtpRequest body, HttpSession session) {
        Object saved = session.getAttribute("registrationOtp"), expiry = session.getAttribute("registrationOtpExpiry"), pending = session.getAttribute("pendingRegistration");
        if (!(saved instanceof String) || !(expiry instanceof Instant expiresAt) || !(pending instanceof RegisterRequest req) || Instant.now().isAfter(expiresAt)) {
            clear(session); return ResponseEntity.badRequest().body(Map.of("message", "Mã OTP đã hết hạn. Vui lòng đăng ký lại để nhận mã mới."));
        }
        if (!((String)saved).equals(body.otp() == null ? "" : body.otp().trim())) return ResponseEntity.badRequest().body(Map.of("message", "Mã OTP không chính xác"));
        try { authService.register(req); clear(session); return ResponseEntity.ok(Map.of("message", "Đăng ký thành công")); }
        catch (EmailAlreadyExistsException e) { clear(session); return ResponseEntity.status(409).body(Map.of("message", e.getMessage())); }
    }
    private Map<String,String> errors(BindingResult result) {
        Map<String,String> errors = new LinkedHashMap<>(); result.getFieldErrors().forEach(e -> errors.putIfAbsent(e.getField(), e.getDefaultMessage())); return errors;
    }
    private void clear(HttpSession session) { session.removeAttribute("registrationOtp"); session.removeAttribute("registrationOtpEmail"); session.removeAttribute("registrationOtpExpiry"); session.removeAttribute("pendingRegistration"); }
    public record OtpRequest(String otp) {}
}

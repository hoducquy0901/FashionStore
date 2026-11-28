package com.fashionstore.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class VuePageInterceptor implements HandlerInterceptor {

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
                           ModelAndView modelAndView) {
        if (modelAndView == null || modelAndView.getViewName() == null
                || modelAndView.getViewName().startsWith("redirect:")) {
            return;
        }
        Object csrf = request.getAttribute("_csrf");
        if (csrf == null) {
            csrf = request.getAttribute(CsrfToken.class.getName());
        }
        if (csrf instanceof CsrfToken csrfToken) {
            modelAndView.addObject("_csrf", csrfToken);
        }
        List<Map<String, String>> validationErrors = new ArrayList<>();
        modelAndView.getModelMap().forEach((key, value) -> {
            if (key.startsWith("org.springframework.validation.BindingResult.") && value instanceof BindingResult result) {
                for (FieldError error : result.getFieldErrors()) {
                    Map<String, String> item = new LinkedHashMap<>();
                    item.put("field", error.getField());
                    item.put("message", error.getDefaultMessage());
                    validationErrors.add(item);
                }
            }
        });
        modelAndView.addObject("validationErrors", validationErrors);
        if ("error/413".equals(modelAndView.getViewName())) {
            modelAndView.addObject("vuePageKind", "upload-error");
        }
        modelAndView.addObject("vuePagePath", request.getRequestURI());
        modelAndView.setViewName("vue-shell");
    }
}

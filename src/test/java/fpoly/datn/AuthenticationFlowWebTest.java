package fpoly.datn;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.when;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.fashionstore.config.SecurityConfig;
import com.fashionstore.config.VuePageConfig;
import com.fashionstore.FashionStoreApplication;
import com.fashionstore.controller.AuthController;
import com.fashionstore.controller.CartController;
import com.fashionstore.controller.GlobalModelAdvice;
import com.fashionstore.controller.LoginController;
import com.fashionstore.repository.CategoryRepository;
import com.fashionstore.service.AuthService;
import com.fashionstore.service.CartService;
import com.fashionstore.web.VuePageInterceptor;
import com.fashionstore.web.VueShellViewResolver;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@WebMvcTest(controllers = {LoginController.class, AuthController.class, CartController.class})
@ContextConfiguration(classes = FashionStoreApplication.class)
@Import({SecurityConfig.class, GlobalModelAdvice.class, VuePageConfig.class, VuePageInterceptor.class,
        VueShellViewResolver.class})
class AuthenticationFlowWebTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private CartService cartService;

    @MockitoBean
    private CategoryRepository categoryRepository;

    @Test
    void loginAndRegistrationPagesRenderVueShellWithCsrf() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"app\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("_csrf")));

        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("registerRequest")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("_csrf")));
    }

    @Test
    void anonymousUserCannotOpenCartAndIsSentToLogin() throws Exception {
        mockMvc.perform(get("/cart"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/login")));
    }

    @Test
    void loginAndRegistrationRejectRequestsWithoutCsrf() throws Exception {
        mockMvc.perform(post("/login").param("email", "invalid@example.test").param("password", "wrong"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/register").param("fullname", "Test User")
                        .param("phone", "0912345678").param("email", "invalid@example.test")
                        .param("password", "secret1").param("confirmPassword", "secret1"))
                .andExpect(status().isForbidden());
    }

    @Test
    void loginAcceptsValidCredentialsAndRedirectsToHome() throws Exception {
        String email = "customer@example.test";
        when(authService.loadUserByUsername(email)).thenReturn(User.withUsername(email)
                .password(passwordEncoder.encode("secret1")).roles("CUSTOMER").build());
        CsrfPage csrf = csrfPage("/login");

        mockMvc.perform(post("/login").session(csrf.session()).param(csrf.parameterName(), csrf.token())
                        .param("email", email).param("password", "secret1"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void registrationValidationKeepsUserInputAndValidRequestRedirectsToLogin() throws Exception {
        CsrfPage invalidFormCsrf = csrfPage("/register");
        mockMvc.perform(post("/register").session(invalidFormCsrf.session())
                        .param(invalidFormCsrf.parameterName(), invalidFormCsrf.token())
                        .param("fullname", "Test User").param("phone", "0912345678")
                        .param("email", "customer@example.test").param("password", "secret1")
                        .param("confirmPassword", "different"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("confirmPassword")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Test User")));

        CsrfPage validFormCsrf = csrfPage("/register");
        mockMvc.perform(post("/register").session(validFormCsrf.session())
                        .param(validFormCsrf.parameterName(), validFormCsrf.token())
                        .param("fullname", "Test User").param("phone", "0912345678")
                        .param("email", "customer@example.test").param("password", "secret1")
                        .param("confirmPassword", "secret1"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/login"));
    }

    private CsrfPage csrfPage(String path) throws Exception {
        MvcResult result = mockMvc.perform(get(path)).andExpect(status().isOk()).andReturn();
        String body = result.getResponse().getContentAsString();
        int csrfStart = body.indexOf("\"_csrf\":{");
        if (csrfStart < 0) throw new AssertionError("Vue page did not include its CSRF token");
        String csrfData = body.substring(csrfStart);
        Matcher tokenMatcher = Pattern.compile("\"token\":\"([^\"]+)\"").matcher(csrfData);
        Matcher parameterMatcher = Pattern.compile("\"parameterName\":\"([^\"]+)\"").matcher(csrfData);
        if (!tokenMatcher.find() || !parameterMatcher.find()) {
            throw new AssertionError("Vue page did not include its CSRF token");
        }
        return new CsrfPage((MockHttpSession) result.getRequest().getSession(false), parameterMatcher.group(1),
                tokenMatcher.group(1));
    }

    private record CsrfPage(MockHttpSession session, String parameterName, String token) { }
}

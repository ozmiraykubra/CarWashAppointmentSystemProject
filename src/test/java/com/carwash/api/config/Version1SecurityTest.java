package com.carwash.api.config;

import com.carwash.api.controller.AuthController;
import com.carwash.api.controller.AdminAppointmentController;
import com.carwash.api.controller.AdminBusinessSettingController;
import com.carwash.api.controller.AdminClosedDateController;
import com.carwash.api.controller.AdminUserController;
import com.carwash.api.controller.AdminWashServiceController;
import com.carwash.api.controller.AdvancedAppointmentController;
import com.carwash.api.controller.CompanyPriceController;
import com.carwash.api.controller.DashboardController;
import com.carwash.api.controller.PasswordResetController;
import com.carwash.api.security.JwtAuthFilter;
import com.carwash.api.security.JwtService;
import com.carwash.api.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        AuthController.class,
        PasswordResetController.class,
        AdminAppointmentController.class,
        AdminBusinessSettingController.class,
        AdminClosedDateController.class,
        AdminUserController.class,
        AdminWashServiceController.class,
        AdvancedAppointmentController.class,
        CompanyPriceController.class,
        DashboardController.class
})
@Import({SecurityConfig.class, Version1SecurityTest.TestCorsConfiguration.class})
@org.springframework.test.context.TestPropertySource(properties = "app.version1.enabled=false")
class Version1SecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RequestMappingHandlerMapping handlerMapping;

    @MockBean
    private AuthenticationProvider authenticationProvider;

    @MockBean
    private AuthService authService;

    @TestConfiguration
    static class TestCorsConfiguration {
        @Bean
        JwtAuthFilter jwtAuthFilter() {
            return new JwtAuthFilter(org.mockito.Mockito.mock(JwtService.class),
                    org.mockito.Mockito.mock(UserDetailsService.class));
        }

        @Bean
        CorsConfigurationSource corsConfigurationSource() {
            return new UrlBasedCorsConfigurationSource();
        }
    }

    @Test
    void passwordResetIsDeniedBySecurityWhenVersion1IsOff() throws Exception {
        org.junit.jupiter.api.Assertions.assertFalse(handlerMapping.getHandlerMethods().keySet().stream()
                .anyMatch(mapping -> mapping.getPatternValues().contains("/auth/forgot-password")));
        mockMvc.perform(request(HttpMethod.POST, "/auth/forgot-password"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminRoutesAreDeniedBySecurityWhenVersion1IsOff() throws Exception {
        mockMvc.perform(request(HttpMethod.GET, "/admin/dashboard/stats"))
                .andExpect(status().isForbidden());
    }

    @Test
    void advancedCustomerAppointmentRoutesAreDeniedBySecurityWhenVersion1IsOff() throws Exception {
        mockMvc.perform(request(HttpMethod.POST, "/appointments/my/10/pay"))
                .andExpect(status().isForbidden());
        mockMvc.perform(request(HttpMethod.PATCH, "/appointments/my/10/reschedule"))
                .andExpect(status().isForbidden());
    }
}

package com.carwash.api.config;

import com.carwash.api.controller.AuthController;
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
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, Version1SecurityTest.TestCorsConfiguration.class})
class Version1SecurityTest {

    @Autowired
    private MockMvc mockMvc;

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

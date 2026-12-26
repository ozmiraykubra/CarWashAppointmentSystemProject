package com.carwash.api.config;

import com.carwash.api.controller.*;
import com.carwash.api.dto.response.AppointmentResponse;
import com.carwash.api.repository.CompanyServicePriceRepository;
import com.carwash.api.repository.UserRepository;
import com.carwash.api.repository.WashServiceRepository;
import com.carwash.api.security.JwtAuthFilter;
import com.carwash.api.security.JwtService;
import com.carwash.api.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        PasswordResetController.class, AdminAppointmentController.class, AdvancedAppointmentController.class,
        AdminUserController.class, AdminWashServiceController.class, AdminBusinessSettingController.class,
        AdminClosedDateController.class, DashboardController.class, CompanyPriceController.class
})
@org.springframework.test.context.TestPropertySource(properties = "app.version1.enabled=true")
@Import({SecurityConfig.class, Version1EnabledControllerTest.TestBeans.class})
class Version1EnabledControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private RequestMappingHandlerMapping handlerMapping;

    @MockBean private PasswordResetService passwordResetService;
    @MockBean private Version1AppointmentService appointmentService;
    @MockBean private AdminUserService adminUserService;
    @MockBean private AdminWashService adminWashService;
    @MockBean private AdminBusinessSettingService adminBusinessSettingService;
    @MockBean private AdminClosedDateService adminClosedDateService;
    @MockBean private DashboardService dashboardService;
    @MockBean private CompanyServicePriceRepository companyPriceRepository;
    @MockBean private UserRepository userRepository;
    @MockBean private WashServiceRepository washServiceRepository;
    @MockBean private AuthenticationProvider authenticationProvider;

    @TestConfiguration
    static class TestBeans {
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
    void version1ControllersRegisterOriginalPathsWhenEnabled() {
        var paths = handlerMapping.getHandlerMethods().keySet().stream()
                .flatMap(mapping -> mapping.getPatternValues().stream()).collect(java.util.stream.Collectors.toSet());
        assertTrue(paths.contains("/auth/forgot-password"));
        assertTrue(paths.contains("/admin/appointments"));
        assertTrue(paths.contains("/admin/users"));
        assertTrue(paths.contains("/admin/services"));
        assertTrue(paths.contains("/appointments/my/{id}/pay"));
    }

    @Test
    void adminRoutesStillRequireAdminAuthenticationWhenEnabled() throws Exception {
        mockMvc.perform(request(HttpMethod.GET, "/admin/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void customerCannotApproveAnAppointment() throws Exception {
        mockMvc.perform(patch("/admin/appointments/10/status")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"APPROVED\"}"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(appointmentService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void unknownStatusIsABadRequest() throws Exception {
        mockMvc.perform(patch("/admin/appointments/10/status")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"UNKNOWN\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(appointmentService);
    }

    @Test
    @WithMockUser(username = "customer@example.com", roles = "CUSTOMER")
    void paymentReturnsTheFlagUsedByTheFrontendAndTheOriginalField() throws Exception {
        when(appointmentService.markAsPaid("customer@example.com", 10L))
                .thenReturn(AppointmentResponse.builder().id(10L).isPaid(true).build());

        mockMvc.perform(post("/appointments/my/10/pay"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paid").value(true))
                .andExpect(jsonPath("$.isPaid").value(true));
    }

    @Test
    void resetRequiresATokenAndValidNewPassword() throws Exception {
        mockMvc.perform(post("/auth/reset-password").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"demo\",\"newPassword\":\"123\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/auth/forgot-password").contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(passwordResetService);
    }

    @ParameterizedTest
    @ValueSource(strings = {"null", "-1", "1.123", "100000000"})
    @WithMockUser(roles = "ADMIN")
    void invalidCompanyPricesAreRejectedBeforeLookup(String amount) throws Exception {
        mockMvc.perform(put("/admin/users/3/prices/7").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customPrice\":" + amount + "}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(companyPriceRepository, userRepository, washServiceRepository);
    }
}

package com.carwash.api.config;

import com.carwash.api.controller.AddressController;
import com.carwash.api.controller.AppointmentController;
import com.carwash.api.controller.AuthController;
import com.carwash.api.controller.BusinessSettingController;
import com.carwash.api.controller.ClosedDateController;
import com.carwash.api.controller.UserController;
import com.carwash.api.controller.VehicleController;
import com.carwash.api.controller.WashServiceController;
import com.carwash.api.repository.CompanyServicePriceRepository;
import com.carwash.api.repository.UserRepository;
import com.carwash.api.security.JwtAuthFilter;
import com.carwash.api.security.JwtService;
import com.carwash.api.service.AddressService;
import com.carwash.api.service.AppointmentService;
import com.carwash.api.service.AuthService;
import com.carwash.api.service.BusinessSettingService;
import com.carwash.api.service.ClosedDateService;
import com.carwash.api.service.UserService;
import com.carwash.api.service.VehicleService;
import com.carwash.api.service.WashServiceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

@WebMvcTest(controllers = {
        AuthController.class, UserController.class, AddressController.class, VehicleController.class,
        AppointmentController.class, WashServiceController.class, BusinessSettingController.class,
        ClosedDateController.class
})
@Import({SecurityConfig.class, Version0ApiContractTest.TestBeans.class})
class Version0ApiContractTest {

    @Autowired
    private RequestMappingHandlerMapping handlerMapping;

    @MockBean private AuthService authService;
    @MockBean private UserService userService;
    @MockBean private AddressService addressService;
    @MockBean private VehicleService vehicleService;
    @MockBean private AppointmentService appointmentService;
    @MockBean private WashServiceService washServiceService;
    @MockBean private BusinessSettingService businessSettingService;
    @MockBean private ClosedDateService closedDateService;
    @MockBean private AuthenticationProvider authenticationProvider;
    @MockBean private CompanyServicePriceRepository companyServicePriceRepository;
    @MockBean private UserRepository userRepository;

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
    void frontendVersion0RoutesRemainMapped() {
        Set<String> routes = handlerMapping.getHandlerMethods().entrySet().stream()
                .flatMap(entry -> entry.getKey().getMethodsCondition().getMethods().stream()
                        .flatMap(method -> entry.getKey().getPatternValues().stream()
                                .map(path -> method.name() + " " + path)))
                .collect(Collectors.toSet());

        Map<String, String> required = Map.ofEntries(
                Map.entry("POST /auth/register/individual", "individual registration"),
                Map.entry("POST /auth/register/corporate", "corporate registration"),
                Map.entry("POST /auth/login", "login"),
                Map.entry("POST /auth/refresh-token", "token refresh"),
                Map.entry("GET /users/me", "profile read"),
                Map.entry("PUT /users/me", "profile update"),
                Map.entry("GET /users/me/vehicles", "vehicle list"),
                Map.entry("GET /users/me/addresses", "address list"),
                Map.entry("GET /appointments/available-slots", "slot lookup"),
                Map.entry("POST /appointments", "booking"),
                Map.entry("GET /appointments/my", "customer appointment list"),
                Map.entry("DELETE /appointments/my/{id}", "cancellation"),
                Map.entry("GET /services", "public service list"),
                Map.entry("GET /settings", "public settings"),
                Map.entry("GET /admin/closed-dates", "public closed-date list"));

        required.forEach((route, description) ->
                assertTrue(routes.contains(route), () -> "Missing frontend route for " + description + ": " + route));
    }
}

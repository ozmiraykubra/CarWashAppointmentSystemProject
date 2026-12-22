package com.carwash.api.service.impl;

import com.carwash.api.dto.request.auth.CorporateRegisterRequest;
import com.carwash.api.dto.request.auth.IndividualRegisterRequest;
import com.carwash.api.dto.request.auth.LoginRequest;
import com.carwash.api.dto.response.AuthResponse;
import com.carwash.api.entity.Address;
import com.carwash.api.entity.User;
import com.carwash.api.enums.Role;
import com.carwash.api.enums.UserType;
import com.carwash.api.exception.BusinessException;
import com.carwash.api.repository.AddressRepository;
import com.carwash.api.repository.UserRepository;
import com.carwash.api.security.JwtService;
import com.carwash.api.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Override
    @Transactional
    public AuthResponse registerIndividual(IndividualRegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Bu e-posta adresi zaten kayıtlı: " + request.getEmail());
        }
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phone(request.getPhone())
                .role(Role.CUSTOMER)
                .userType(UserType.INDIVIDUAL)
                .isActive(true)
                .build();
        User savedUser = userRepository.save(user);
        addressRepository.save(buildAddress(savedUser, request.getAddress()));
        return buildAuthResponse(savedUser);
    }

    @Override
    @Transactional
    public AuthResponse registerCorporate(CorporateRegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Bu e-posta adresi zaten kayıtlı: " + request.getEmail());
        }
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phone(request.getPhone())
                .companyName(request.getCompanyName())
                .taxNumber(request.getTaxNumber())
                .role(Role.CUSTOMER)
                .userType(UserType.CORPORATE)
                .isActive(true)
                .build();
        User savedUser = userRepository.save(user);
        addressRepository.save(buildAddress(savedUser, request.getAddress()));
        return buildAuthResponse(savedUser);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessException("Kullanıcı bulunamadı."));
        return buildAuthResponse(user);
    }

    @Override
    public AuthResponse refreshToken(String refreshToken) {
        String email = jwtService.extractUsername(refreshToken);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Kullanıcı bulunamadı."));
        if (!jwtService.isTokenValid(refreshToken, user)) {
            throw new BusinessException("Geçersiz veya süresi dolmuş refresh token.");
        }
        return AuthResponse.builder()
                .accessToken(jwtService.generateAccessToken(user))
                .refreshToken(jwtService.generateRefreshToken(user))
                .tokenType("Bearer")
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }

    private Address buildAddress(User user, com.carwash.api.dto.request.address.AddressRequest req) {
        return Address.builder()
                .user(user)
                .label(req.getLabel())
                .street(req.getStreet())
                .district(req.getDistrict())
                .city(req.getCity())
                .postalCode(req.getPostalCode())
                .country(req.getCountry() != null ? req.getCountry() : "Türkiye")
                .isDefault(true)
                .build();
    }

    private AuthResponse buildAuthResponse(User user) {
        return AuthResponse.builder()
                .accessToken(jwtService.generateAccessToken(user))
                .refreshToken(jwtService.generateRefreshToken(user))
                .tokenType("Bearer")
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }
}


package com.rbcauth.security;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.rbcauth.model.User;
import com.rbcauth.repository.UserRepository;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AuthSuccessHandler implements AuthenticationSuccessHandler {
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String provider = authentication.getAuthorities().stream().findFirst().map(Object::toString).orElse("OAUTH");
        String providerId = oAuth2User.getName();
        Optional<User> userOpt = userRepository.findByProviderAndProviderId(authentication.getName(), providerId);

        if (userOpt.isEmpty()) {
            String email = (String) oAuth2User.getAttribute("email");
            userOpt = userRepository.findByEmail(email);
        }

        User user = userOpt.orElseThrow();

        List<String> roles = user.getRoles().stream().map(Role -> Role.getName()).collect(Collectors.toList());

        Map<String, Object> extra = new HashMap<>();
        extra.put("name", user.getName());
        extra.put("email", user.getEmail());

        String token = jwtUtil.generateToken(user.getEmail(), roles, extra);
        response.getWriter().write("{\"token\":\"" + token + "\"}");

    }

}

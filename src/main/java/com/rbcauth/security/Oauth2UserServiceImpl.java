package com.rbcauth.security;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import com.rbcauth.model.Role;
import com.rbcauth.model.User;
import com.rbcauth.repository.RoleRepository;
import com.rbcauth.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class Oauth2UserServiceImpl extends DefaultOAuth2UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String provider = userRequest.getClientRegistration().getRegistrationId();
        String providerId = oAuth2User.getName();
        String email = (String) oAuth2User.getAttribute("email");
        String name = (String) oAuth2User.getAttribute("name");

        Optional<User> userOpt = userRepository.findByProviderAndProviderId(provider, providerId);

        User user = userOpt.orElseGet(() -> {
            Role role = roleRepository.findByName("ROLE_USER")
                    .orElseGet(() -> roleRepository.save(new Role("ROLE_USER")));

            Set<Role> roles = new HashSet<>();
            roles.add(role);

            return new User(email, name, provider, providerId, roles);
        });

        boolean changed = false;
        if (user.getEmail() == null && email != null) {
            user.setEmail(email);
            changed = true;
        }

        if (user.getName() == null && name != null) {
            user.setName(name);
            changed = true;
        }

        if (changed) {
            userRepository.save(user);
        }

        return oAuth2User;
    }

}

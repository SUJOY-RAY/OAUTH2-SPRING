package com.rbcauth.controller;

import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class TestController {

    @GetMapping("/")
    @ResponseBody
    public String home() {
        return "Backend is running 🚀";
    }

    @GetMapping("/public")
    @ResponseBody
    public Map<String, String> publicEndpoint(@RequestParam(required = false, defaultValue = "") String param) {
        return Map.of("msg", "this is public", "param", param);
    }

    @GetMapping("/me")
    public String mePage(@AuthenticationPrincipal Jwt jwt, Model model) {
        model.addAttribute("sub", jwt.getSubject());
        model.addAttribute("claims", jwt.getClaims());
        return "me";
    }

    @GetMapping("/admin/secret")
    @ResponseBody
    public Map<String, String> adminSecret() {
        return Map.of("secret", "only for ROLE_ADMIN");
    }
}

package com.taro5453.controller;

import com.taro5453.entity.User;
import com.taro5453.security.CustomUserDetailsService;
import com.taro5453.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    private final CustomUserDetailsService customUserDetailsService;
    @Autowired
    public UserController(UserService userService,  CustomUserDetailsService customUserDetailsService) {
        this.userService = userService;
        this.customUserDetailsService = customUserDetailsService;
    }
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        Map<String, Object> json = new HashMap<>();
        User user = userService.register(username, password);
        if (user != null) {
            json.put("success", true);
            json.put("message", "register success");
            json.put("id", user.getId());
            json.put("username", user.getUsername());
        }
        else {
            json.put("success", false);
            json.put("message", "register fail");
        }
        return json;
    }
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body, HttpServletRequest request) {
        String username = body.get("username");
        String password = body.get("password");
        Map<String, Object> json = new HashMap<>();
        boolean loginSuccessful = userService.checkPassword(username, password);
        if (loginSuccessful) {
            // Manual authentication
            UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);
            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

            // Set SecurityContext
            SecurityContextHolder.getContext().setAuthentication(auth);

            HttpSession session = request.getSession(true);
            session.setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());
            // Json
            json.put("success", true);
            json.put("message", "login success");
            json.put("sessionId", session.getId());
        } else {
            json.put("success", false);
            json.put("message", "login fail");
        }
        return json;
    }
    @PostMapping("/logout")
    public Map<String, Object> logout(HttpServletRequest request) {
        request.getSession().invalidate();
        SecurityContextHolder.clearContext();

        Map<String, Object> json = new HashMap<>();
        json.put("success", true);
        json.put("message", "logout success");
        return json;
    }

}

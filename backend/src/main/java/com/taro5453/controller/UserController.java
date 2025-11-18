package com.taro5453.controller;

import com.taro5453.entity.User;
import com.taro5453.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }
    @PostMapping("/register")
    public Map<String, Object> register(@RequestParam String username, @RequestParam String password) {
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
    public Map<String, Object> login(@RequestParam String username, @RequestParam String password) {
        boolean loginSuccessful = userService.checkPassword(username, password);
        Map<String, Object> json = new HashMap<>();
        if (loginSuccessful) {
            json.put("success", true);
            json.put("message", "login success");
        }
        else {
            json.put("success", false);
            json.put("message", "login fail");
        }
        return json;
    }

}

package com.taro5453.service;

import com.taro5453.entity.User;
import com.taro5453.repository.UserRepository;
import com.taro5453.security.SecurityConfig;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    public User register(String username, String password) {
        // Input validation
        if  (username == null || password == null) return null;
        else username = username.toLowerCase();
        // Username already exists
        if (userRepository.existsByUsername(username)) return null;
        // Create a user object
        User user = new User();
        user.setUsername(username);
        //String salt = BCrypt.gensalt();
        //user.setHashedPassword(BCrypt.hashpw(password, salt));
        user.setHashedPassword(passwordEncoder.encode(password));
        return userRepository.save(user);
    }
    public boolean checkPassword(String username, String password) {
        if  (username == null || password == null) return false;
        else username = username.toLowerCase();
        Optional<User> user = userRepository.findByUsername(username);
        if (user.isPresent()) {
            return passwordEncoder.matches(password, user.get().getHashedPassword());
        }
        return false;
    }
    public Optional<User> getUser(String username) {
        return userRepository.findByUsername(username);
    }
}

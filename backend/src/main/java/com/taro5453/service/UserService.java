package com.taro5453.service;

import com.taro5453.entity.User;
import com.taro5453.repository.UserRepository;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;
    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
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
        String salt = BCrypt.gensalt();
        user.setHashedPassword(BCrypt.hashpw(password, salt));
        return userRepository.save(user);
    }
    public boolean checkPassword(String username, String password) {
        if  (username == null || password == null) return false;
        else username = username.toLowerCase();
        Optional<User> user = userRepository.findByUsername(username);
        if (user.isPresent()) {
            return BCrypt.checkpw(password, user.get().getHashedPassword());
        }
        return false;
    }
}

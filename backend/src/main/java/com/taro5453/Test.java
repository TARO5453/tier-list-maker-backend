package com.taro5453;

import com.taro5453.entity.Item;
import com.taro5453.entity.User;
import com.taro5453.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class Test implements CommandLineRunner {
    @Autowired
    private UserRepository userRepository;

    @Override
    public void run(String... args) {
        System.out.println("===== Repository Test Started =====");

        // Create new user
        User u = new User();
        u.setName("test");
        u.setHashedPassword("123");

        userRepository.save(u);

        System.out.println("Saved user ID: " + u.getId());
        System.out.println("Find all users: " + userRepository.findAll());

        System.out.println("Done");
    }
}
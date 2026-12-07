package com.example.UrlShortener.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.UrlShortener.DTO.UserCredentials;
import com.example.UrlShortener.Entity.User;
import com.example.UrlShortener.Repository.UserRepository;
import com.example.UrlShortener.Security.JwtUtil;

@Service
public class AuthService {

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    public void signUp(UserCredentials credentials) {
        String hashedPassword = passwordEncoder.encode(credentials.getPassword());
        User user = new User();
        user.setUsername(credentials.getUsername());
        user.setPasswordHash(hashedPassword);
        user.setRole("user");
        userRepository.save(user);
    }
    
    public String loginIn(UserCredentials credentials)
    {
        User user = userRepository.findByUsername(credentials.getUsername());
        if(user != null && passwordEncoder.matches(credentials.getPassword(), user.getPasswordHash()))
        {
            return jwtUtil.generateToken(user.getUsername(), user.getRole());
        }
        else if(user == null)
        {
            throw new RuntimeException("User not found");
        }
        else
        throw new RuntimeException("Invalid username or password");
    }
}

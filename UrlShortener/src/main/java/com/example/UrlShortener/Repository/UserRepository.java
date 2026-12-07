package com.example.UrlShortener.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.UrlShortener.Entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);   
    
}

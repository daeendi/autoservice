package com.example.autoservice.service;

import com.example.autoservice.exception.BusinessLogicException;
import com.example.autoservice.model.User;
import com.example.autoservice.model.UserRole;
import com.example.autoservice.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(User user) {
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new BusinessLogicException("Email не может быть пустым");
        }
        Optional<User> existing = userRepository.findByEmail(user.getEmail());
        if (existing.isPresent()) {
            throw new BusinessLogicException("Пользователь с таким email уже существует");
        }
        return userRepository.save(user);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public List<User> findByRole(UserRole role) {
        return userRepository.findByRole(role);
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public boolean delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new com.example.autoservice.exception.ResourceNotFoundException("Пользователь с ID " + id + " не найден");
        }
        userRepository.deleteById(id);
        return true;
    }
}
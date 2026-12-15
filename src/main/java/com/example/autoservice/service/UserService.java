package com.example.autoservice.service;

import com.example.autoservice.exception.BusinessLogicException;
import com.example.autoservice.exception.ResourceNotFoundException;
import com.example.autoservice.model.User;
import com.example.autoservice.model.UserRole;
import com.example.autoservice.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(User user) {
        log.info("Попытка регистрации пользователя с email: {}", user.getEmail());

        if (user.getEmail() == null || user.getEmail().isBlank()) {
            log.warn("Регистрация отклонена: email пустой");
            throw new BusinessLogicException("Email не может быть пустым");
        }

        Optional<User> existing = userRepository.findByEmail(user.getEmail());
        if (existing.isPresent()) {
            log.warn("Регистрация отклонена: email {} уже занят", user.getEmail());
            throw new BusinessLogicException("Пользователь с таким email уже существует");
        }

        User saved = userRepository.save(user);
        log.info("Пользователь успешно создан с ID: {} и ролью: {}", saved.getId(), saved.getRole());
        return saved;
    }

    public Optional<User> findById(Long id) {
        log.debug("Поиск пользователя по ID: {}", id);
        return userRepository.findById(id);
    }
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public List<User> findByRole(UserRole role) {
        log.info("Запрос списка пользователей с ролью: {}", role);
        return userRepository.findByRole(role);
    }

    public List<User> findAll() {
        log.info("Запрос списка всех пользователей");
        return userRepository.findAll();
    }

    public boolean delete(Long id) {
        log.info("Попытка удаления пользователя с ID: {}", id);
        if (!userRepository.existsById(id)) {
            log.error("Удаление невозможно: пользователь с ID {} не найден", id);
            throw new ResourceNotFoundException("Пользователь с ID " + id + " не найден");
        }
        userRepository.deleteById(id);
        log.info("Пользователь с ID {} успешно удалён", id);
        return true;
    }

}
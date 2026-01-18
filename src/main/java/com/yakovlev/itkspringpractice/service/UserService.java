package com.yakovlev.itkspringpractice.service;

import com.yakovlev.itkspringpractice.dto.UserDTO;
import com.yakovlev.itkspringpractice.model.User;
import com.yakovlev.itkspringpractice.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Created by alexi on 17.01.2026
 */

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).
                orElseThrow(() -> new EntityNotFoundException("Пользователь с id " +
                        id + " не найден."));
    }

    @Transactional
    public User createUser(UserDTO userDTO) {
        if (userRepository.existsByEmail(userDTO.getEmail())) {
            throw new IllegalArgumentException("Пользователь с email " +
                    userDTO.getEmail() + " уже существует");
        }

        User user = new User();
        user.setUsername(userDTO.getUsername());
        user.setEmail(userDTO.getEmail());

        return userRepository.save(user);
    }

    @Transactional
    public User updateUser(Long id, UserDTO userDTO) {
        User user = getUserById(id);

        if (!user.getEmail().equals(userDTO.getEmail()) &&
        userRepository.existsByEmail(userDTO.getEmail())) {
            throw new IllegalArgumentException("Пользователь с email " +
                    userDTO.getEmail() + " уже существует.");
        }

        user.setUsername(userDTO.getUsername());
        user.setEmail(userDTO.getEmail());

        return userRepository.save(user);
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = getUserById(id);
        userRepository.delete(user);
    }
}

package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.User;

public interface UserService {
    User saveUser(User user);
    User findByEmail(String email);
    User findByUsername(String username);
}

package lt.lukasramonas.MrNutsBank.service;

import lt.lukasramonas.MrNutsBank.dto.UserDto;
import lt.lukasramonas.MrNutsBank.model.User;

import java.util.List;
import java.util.Optional;

interface UserService {
    User register(UserDto userDto);
    List<User> findAll();
    Optional<User> findById();
    Optional<User> findByUsername();
    void delete(Long id);
}

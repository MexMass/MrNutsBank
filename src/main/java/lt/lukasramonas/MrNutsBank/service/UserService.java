package lt.lukasramonas.MrNutsBank.service;

import lt.lukasramonas.MrNutsBank.dto.UserDto;
import lt.lukasramonas.MrNutsBank.dto.VerifyEmailDto;
import lt.lukasramonas.MrNutsBank.model.User;

import java.util.List;

interface UserService {
    User register(UserDto userDto, boolean enabled);
    void verifyEmail(VerifyEmailDto verifyEmailDto);
    void resendVerificationEmail(String emailOrUsername);
    List<UserDto> findAll();
    UserDto findById(Long id);
    User findByEmail(String email);
    void delete(Long id);
}
package lt.lukasramonas.MrNutsBank.service;

import lt.lukasramonas.MrNutsBank.dto.UserDto;

import java.util.List;

interface UserService {
    UserDto register(UserDto userDto, boolean enabled);
    void verifyEmail(VerifyEmailDto verifyEmailDto);
    void resendVerificationEmail(String emailOrUsername);
    List<UserDto> findAll();
    UserDto findById(Long id);
    UserDto findByUsername(String username);
    UserDto findByEmail(String email);
    void delete(Long id);
}
package lt.lukasramonas.MrNutsBank.service;

import jakarta.transaction.Transactional;
import lt.lukasramonas.MrNutsBank.dto.PasswordResetDto;
import lt.lukasramonas.MrNutsBank.dto.UserDto;
import lt.lukasramonas.MrNutsBank.dto.VerifyEmailDto;
import lt.lukasramonas.MrNutsBank.model.CodeEmail;
import lt.lukasramonas.MrNutsBank.model.User;
import lt.lukasramonas.MrNutsBank.repository.UserRepository;
import lt.lukasramonas.MrNutsBank.util.Enum.CodeEmailType;
import lt.lukasramonas.MrNutsBank.util.UserMapper;
import lt.lukasramonas.MrNutsBank.util.exceptions.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Override
    @Transactional
    public User register(UserDto userDto, boolean enabled) {

        if(userDto.getPassword() != null)
            userDto.setPassword(new BCryptPasswordEncoder(12).encode(userDto.getPassword()));

        userDto.setEnabled(enabled);
        userDto.setRole("USER");

        User user = userRepository.save(UserMapper.toUser(userDto));

        if(!enabled)
            emailService.sendVerificationEmail(user);

        return user;
    }

    @Override
    @Transactional
    public void verifyEmail(VerifyEmailDto verifyEmailDto) {

        User user = findByEmail(verifyEmailDto.getEmail());

        if(user.isEnabled())
            throw new UserAlreadyEnabledException();

        CodeEmail codeEmail = emailService.findByUserIdAndType(user.getId(), CodeEmailType.EMAIL_VERIFY);

        if(Objects.equals(codeEmail.getCode(), verifyEmailDto.getCode())) {

            if(codeEmail.getExpiryDate().before(new Date(System.currentTimeMillis())))
                throw new CodeEmailExpiredException();

            user.setEnabled(true);
            userRepository.save(user);
        } else throw new InvalidEmailCodeException();
    }

    @Override
    @Transactional
    public void resendVerificationEmail(String email){

        User user = findByEmail(email);

        if(user.isEnabled())
            throw new UserAlreadyEnabledException();

        emailService.sendVerificationEmail(user);
    }

    @Override
    public void forgotPassword(String email){

        User user = findByEmail(email);

        if(user == null)
            throw new EmailNotFoundException(email);

        if(!user.isEnabled())
            throw new DisabledException("User is disabled");

        emailService.sendForgotPasswordEmail(user);
    }

    @Override
    @Transactional
    public void resetPassword(PasswordResetDto passwordResetDto) {

        User user = findByEmail(passwordResetDto.getEmail());

        if(user == null)
            throw new EmailNotFoundException(passwordResetDto.getEmail());

        CodeEmail codeEmail = emailService.findByUserIdAndType(user.getId(), CodeEmailType.PASSWORD_RESET);

        if(codeEmail == null || !passwordResetDto.getCode().equals(codeEmail.getCode()))
            throw new InvalidEmailCodeException();

        user.setPassword(new BCryptPasswordEncoder(12).encode(passwordResetDto.getPassword()));

        userRepository.save(user);

        emailService.delete(codeEmail);
    }

    @Override
    public List<UserDto> findAll() {
        return userRepository.findAll().stream().map(UserMapper::toDto).toList();
    }

    @Override
    public UserDto findById(Long id) {
        return UserMapper.toDto(userRepository.findById(id).orElseThrow(() -> new UserIdNotFoundException(id)));
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }


    @Override
    public void delete(Long id) {
        userRepository.deleteById(id);
    }
}
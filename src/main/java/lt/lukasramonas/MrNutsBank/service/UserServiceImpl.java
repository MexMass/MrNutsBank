package lt.lukasramonas.MrNutsBank.service;

import jakarta.transaction.Transactional;
import lt.lukasramonas.MrNutsBank.dto.UserDto;
import lt.lukasramonas.MrNutsBank.dto.VerifyEmailDto;
import lt.lukasramonas.MrNutsBank.model.EmailVerification;
import lt.lukasramonas.MrNutsBank.model.User;
import lt.lukasramonas.MrNutsBank.repository.UserRepository;
import lt.lukasramonas.MrNutsBank.util.UserMapper;
import lt.lukasramonas.MrNutsBank.util.exceptions.*;
import org.springframework.beans.factory.annotation.Autowired;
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

        EmailVerification emailVerification = emailService.findVerificationByUserId(user.getId());

        if(Objects.equals(emailVerification.getCode(), verifyEmailDto.getCode())) {

            if(emailVerification.getExpiryDate().before(new Date(System.currentTimeMillis())))
                throw new EmailVerificationExpiredException();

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
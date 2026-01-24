package lt.lukasramonas.MrNutsBank.service;

import jakarta.transaction.Transactional;
import lt.lukasramonas.MrNutsBank.dto.UserDto;
import lt.lukasramonas.MrNutsBank.dto.VerifyEmailDto;
import lt.lukasramonas.MrNutsBank.model.EmailVerification;
import lt.lukasramonas.MrNutsBank.model.User;
import lt.lukasramonas.MrNutsBank.repository.UserRepository;
import lt.lukasramonas.MrNutsBank.util.UserMapper;
import lt.lukasramonas.MrNutsBank.util.ValidationUtil;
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
    public void register(UserDto userDto){
        userDto.setPassword(new BCryptPasswordEncoder(12).encode(userDto.getPassword()));
        User user = UserMapper.toUser(userDto);
        user.setEnabled(false);
        user.setRole("USER");
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void verifyEmail(VerifyEmailDto verifyEmailDto) {

        User user = findByEmailOrUsername(verifyEmailDto.getEmailOrUsername());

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
    public void resendVerificationEmail(String emailOrUsername){

        User user = findByEmailOrUsername(emailOrUsername);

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
    public UserDto findByUsername(String username) {
        User user = userRepository.findByUsername(username).orElse(null);
        if(user != null)
            return UserMapper.toDto(user);
        else
            return null;
    }

    @Override
    public UserDto findByEmail(String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        if(user != null)
            return UserMapper.toDto(user);
        else
            return null;
    }

    @Override
    public void delete(Long id) {
        userRepository.deleteById(id);
    }

    private User findByEmailOrUsername(String emailOrUsername){
        User user;

        if(ValidationUtil.validEmail(emailOrUsername))
            user = userRepository.findByEmail(emailOrUsername).orElseThrow(() -> new EmailNotFoundException(emailOrUsername));
        else
            user = userRepository.findByUsername(emailOrUsername).orElseThrow(() -> new UsernameNotFoundException(emailOrUsername));

        return user;
    }
}

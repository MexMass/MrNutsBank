package lt.lukasramonas.MrNutsBank.service;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lt.lukasramonas.MrNutsBank.dto.EmailDto;
import lt.lukasramonas.MrNutsBank.dto.PasswordResetDto;
import lt.lukasramonas.MrNutsBank.dto.UserDto;
import lt.lukasramonas.MrNutsBank.dto.VerifyEmailDto;
import lt.lukasramonas.MrNutsBank.model.CodeEmail;
import lt.lukasramonas.MrNutsBank.model.OldPassword;
import lt.lukasramonas.MrNutsBank.model.User;
import lt.lukasramonas.MrNutsBank.repository.OldPasswordRepository;
import lt.lukasramonas.MrNutsBank.repository.UserRepository;
import lt.lukasramonas.MrNutsBank.util.Enum.CodeEmailType;
import lt.lukasramonas.MrNutsBank.util.UserMapper;
import lt.lukasramonas.MrNutsBank.util.exceptions.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final EmailService emailService;
    private final OldPasswordRepository oldPasswordRepository;

    public UserServiceImpl(UserRepository userRepository, EmailService emailService, OldPasswordRepository oldPasswordRepository) {
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.oldPasswordRepository = oldPasswordRepository;
    }

    @Override
    public User register(UserDto userDto, boolean enabled) {

        String password = null;

        if(userDto.getPassword() != null)
             password = new BCryptPasswordEncoder(12).encode(userDto.getPassword());

        userDto.setPassword(password);

        userDto.setEnabled(enabled);
        userDto.setRole("USER");

        User user = userRepository.save(UserMapper.toUser(userDto));

        oldPasswordRepository.save(new OldPassword(password, user));

        if(!enabled)
            emailService.sendVerificationEmail(user);

        return user;
    }

    @Override
    public void verifyEmail(VerifyEmailDto verifyEmailDto) {

        User user = findByEmail(verifyEmailDto.getEmail());

        if(user == null)
            throw new EmailNotFoundException(verifyEmailDto.getEmail());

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
    public void resendVerificationEmail(String email){

        User user = findByEmail(email);

        if(user.isEnabled())
            throw new UserAlreadyEnabledException();

        emailService.sendVerificationEmail(user);
    }

    @Override
    public void checkCode(EmailCodeDto emailCodeDto, CodeEmailType codeType) {
        User user = findByEmail(emailCodeDto.getEmail());

        if(user == null)
            throw new InvalidEmailCodeException();

        CodeEmail codeEmail = emailService.findByUserIdAndType(user.getId(), codeType);

        if(codeEmail == null || !emailCodeDto.getCode().equals(codeEmail.getCode()) || !codeType.equals(codeEmail.getType()))
            throw new InvalidEmailCodeException();

        if(codeEmail.getExpiryDate().before(new Date(System.currentTimeMillis())))
            throw new CodeEmailExpiredException();
    }

    @Override
    public void forgotPassword(String email){
        User user = findByEmail(email);

        if(user == null || !user.isEnabled())
            System.out.println("Cannot send forgotPassword for user " + user + ". Either user is null or is not enabled.");
        else
            emailService.sendForgotPasswordEmail(user);
    }

    @Override
    public void resetPassword(PasswordResetDto passwordResetDto) {

        User user = findByEmail(passwordResetDto.getEmail());

        if(user == null)
            throw new InvalidEmailCodeException();

        CodeEmail codeEmail = emailService.findByUserIdAndType(user.getId(), CodeEmailType.PASSWORD_RESET);

        if(codeEmail == null || !passwordResetDto.getCode().equals(codeEmail.getCode()))
            throw new InvalidEmailCodeException();

        if(codeEmail.getExpiryDate().before(new Date(System.currentTimeMillis())))
            throw new CodeEmailExpiredException();

        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(12);

        String password = passwordEncoder.encode(passwordResetDto.getPassword());

        oldPasswordRepository.findAllByUserId(user.getId())
                        .forEach(oldPassword -> {
                            if(passwordEncoder.matches(passwordResetDto.getPassword(), oldPassword.getPassword()))
                                throw new UsedOldPasswordException();
                        });

        user.setPassword(password);

        oldPasswordRepository.save(new OldPassword(password, userRepository.save(user)));

        emailService.delete(codeEmail);
    }

    @Override
    public void updateDetails(UserDto userDto) {
        User user = userRepository.findByEmail(userDto.getEmail()).orElseThrow(() -> new EmailNotFoundException(userDto.getEmail()));

        if(userDto.getBio() != null)
            user.setBio(userDto.getBio());

        if(userDto.getName() != null){
            if(userRepository.findByName(userDto.getName()).isEmpty())
                user.setName(userDto.getName());
            else throw new DataIntegrityViolationException("users_name_key");
        }
        userRepository.save(user);
    }

    @Override
    public void sendChangeEmail(@Valid EmailDto emailDto, Authentication authentication) {
        String currentEmail = (String) authentication.getPrincipal();
        User user = userRepository.findByEmail(currentEmail).orElseThrow(() -> new EmailNotFoundException(currentEmail));

        if(currentEmail.equals(emailDto.getEmail()))
            throw new IllegalArgumentException("New email cannot be current email");

        if(userRepository.findByEmail(emailDto.getEmail()).isPresent())
            throw new IllegalArgumentException("Email already in use");

        emailService.sendNewEmailVerification(user, emailDto.getEmail());
    }

    @Override
    public void changeEmail(VerifyEmailDto verifyEmailDto, Authentication authentication) {
        String currentEmail = (String) authentication.getPrincipal();
        User user = userRepository.findByEmail(currentEmail).orElseThrow(() -> new EmailNotFoundException(currentEmail));

        if(user == null)
            throw new EmailNotFoundException(currentEmail);

        CodeEmail codeEmail = emailService.findByUserIdAndType(user.getId(), CodeEmailType.EMAIL_VERIFY);

        if(codeEmail != null && codeEmail.getCode().equals(verifyEmailDto.getCode())) {

            if(codeEmail.getExpiryDate().before(new Date(System.currentTimeMillis())))
                throw new CodeEmailExpiredException();

            user.setEmail(verifyEmailDto.getEmail());
            userRepository.save(user);
            emailService.delete(codeEmail);
        } else throw new InvalidEmailCodeException();

    }

    @Override
    public void writeLastLogin(String email) {
        User user = findByEmail(email);

        if(user == null)
            throw new EmailNotFoundException(email);

        user.setLastLogin(Timestamp.valueOf(LocalDateTime.now()));

        userRepository.save(user);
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
    public User findByName(String name) {
        return userRepository.findByName(name).orElse(null);
    }

    @Override
    public void delete(Long id) {
        userRepository.deleteById(id);
    }


}
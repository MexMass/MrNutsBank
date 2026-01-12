package lt.lukasramonas.MrNutsBank.service;

import lt.lukasramonas.MrNutsBank.dto.UserDto;
import lt.lukasramonas.MrNutsBank.model.User;
import lt.lukasramonas.MrNutsBank.repository.UserRepository;
import lt.lukasramonas.MrNutsBank.util.UserMapper;
import lt.lukasramonas.MrNutsBank.util.exceptions.EmailNotFoundException;
import lt.lukasramonas.MrNutsBank.util.exceptions.UserIdNotFoundException;
import lt.lukasramonas.MrNutsBank.util.exceptions.UsernameNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void register(UserDto userDto){
        userDto.setPassword(new BCryptPasswordEncoder(12).encode(userDto.getPassword()));
        User user = UserMapper.toUser(userDto);
        user.setEnabled(false);
        user.setRole("USER");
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
}

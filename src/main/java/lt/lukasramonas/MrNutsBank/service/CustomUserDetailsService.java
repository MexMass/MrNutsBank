package lt.lukasramonas.MrNutsBank.service;

import lt.lukasramonas.MrNutsBank.repository.UserRepository;
import lt.lukasramonas.MrNutsBank.util.ValidationUtil;
import lt.lukasramonas.MrNutsBank.util.exceptions.EmailNotFoundException;
import lt.lukasramonas.MrNutsBank.util.exceptions.UsernameNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username){
        if(ValidationUtil.validEmail(username))
            return userRepository.findByEmail(username).orElseThrow(() -> new BadCredentialsException("Bad credentials"));
        else return userRepository.findByUsername(username).orElseThrow(() -> new BadCredentialsException("Bad credentials"));
    }

}

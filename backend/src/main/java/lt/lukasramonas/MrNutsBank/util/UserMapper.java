package lt.lukasramonas.MrNutsBank.util;

import lt.lukasramonas.MrNutsBank.dto.RegisterDto;
import lt.lukasramonas.MrNutsBank.dto.UserDto;
import lt.lukasramonas.MrNutsBank.model.User;

public class UserMapper {

    public static User registerDtoToUser(RegisterDto registerDto){
        User user = new User();
        user.setId(registerDto.getId());
        user.setName(registerDto.getName());
        user.setPassword(registerDto.getPassword());
        user.setEmail(registerDto.getEmail());
        user.setBio(registerDto.getBio());
        user.setEnabled(registerDto.isEnabled());
        user.setRole(registerDto.getRole());
        return user;
    }

    public static User toUser(UserDto userDto){
        User user = new User();
        user.setName(userDto.getName());
        user.setEmail(userDto.getEmail());
        user.setBio(userDto.getBio());
        return user;
    }

    public static UserDto toDto(User user){
        UserDto userDto = new UserDto();
        userDto.setName(user.getName());
        userDto.setEmail(user.getEmail());
        userDto.setBio(user.getBio());
        return userDto;
    }
}

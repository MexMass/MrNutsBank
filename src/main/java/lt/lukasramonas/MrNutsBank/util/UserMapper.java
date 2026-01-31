package lt.lukasramonas.MrNutsBank.util;

import lt.lukasramonas.MrNutsBank.dto.UserDto;
import lt.lukasramonas.MrNutsBank.model.User;

public class UserMapper {

    public static User toUser(UserDto userDto){
        User user = new User();
        user.setId(userDto.getId());
        user.setName(userDto.getName());
        user.setPassword(userDto.getPassword());
        user.setEmail(userDto.getEmail());
        user.setBio(userDto.getBio());
        user.setEnabled(userDto.isEnabled());
        user.setRole(userDto.getRole());
        return user;
    }

    public static UserDto toDto(User user){
        UserDto userDto = new UserDto();
        userDto.setId(user.getId());
        userDto.setName(user.getName());
        userDto.setPassword(user.getPassword());
        userDto.setEmail(user.getEmail());
        userDto.setBio(user.getBio());
        userDto.setEnabled(user.isEnabled());
        userDto.setRole(user.getRole());
        return userDto;
    }
}

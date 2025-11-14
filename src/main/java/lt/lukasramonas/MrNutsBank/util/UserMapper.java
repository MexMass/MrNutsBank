package lt.lukasramonas.MrNutsBank.util;

import lt.lukasramonas.MrNutsBank.dto.UserDto;
import lt.lukasramonas.MrNutsBank.model.User;

public class UserMapper {

    public static User toUser(UserDto userDto){
        User user = new User();
        user.setName(userDto.getName());
        user.setUsername(userDto.getUsername());
        user.setPassword(userDto.getPassword());
        user.setEmail(userDto.getEmail());
        return user;
    }

    public static UserDto toDto(User user){
        UserDto userDto = new UserDto();
        userDto.setName(user.getName());
        userDto.setUsername(user.getUsername());
        userDto.setPassword(user.getPassword());
        userDto.setEmail(user.getEmail());
        return userDto;
    }
}

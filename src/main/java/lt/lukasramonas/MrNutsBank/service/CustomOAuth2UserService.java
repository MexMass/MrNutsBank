package lt.lukasramonas.MrNutsBank.service;

import lt.lukasramonas.MrNutsBank.util.OAuth2Util;
import lt.lukasramonas.MrNutsBank.auth.common.CustomAbstractOAuth2UserInfo;
import lt.lukasramonas.MrNutsBank.dto.UserDto;
import lt.lukasramonas.MrNutsBank.util.UserMapper;
import lt.lukasramonas.MrNutsBank.util.exceptions.EmailNotFoundException;
import lt.lukasramonas.MrNutsBank.util.exceptions.OAuth0ProviderNoEmailException;
import lt.lukasramonas.MrNutsBank.util.exceptions.UsernameNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    @Autowired
    UserServiceImpl userService;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest oAuth2UserRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(oAuth2UserRequest);
        return processOAuth2User(oAuth2User, oAuth2UserRequest);
    }

    private OAuth2User processOAuth2User(OAuth2User oAuth2User, OAuth2UserRequest oAuth2UserRequest) {
        String clientRegistrationId = oAuth2UserRequest.getClientRegistration().getRegistrationId();
        CustomAbstractOAuth2UserInfo customAbstractOAuth2UserInfo = OAuth2Util.getOAuth2UserInfo(clientRegistrationId, oAuth2User.getAttributes());

        // Check if email is provided by the OAuthProvider
        if(customAbstractOAuth2UserInfo.getEmail() == null)
            throw new OAuth0ProviderNoEmailException(clientRegistrationId);

        UserDto userDto = null;

        // If email exists in db -> log in, otherwise -> register new user
        try{
            userDto = userService.findByEmail(customAbstractOAuth2UserInfo.getEmail());
        } catch (EmailNotFoundException ignore){
            userDto = registerNewOAuthUser(oAuth2UserRequest, customAbstractOAuth2UserInfo);
        }

        return UserMapper.toUser(userDto);
    }

    private UserDto registerNewOAuthUser(OAuth2UserRequest oAuth2UserRequest, CustomAbstractOAuth2UserInfo customAbstractOAuth2UserInfo) {
        UserDto userDto = new UserDto();
        userDto.setName(customAbstractOAuth2UserInfo.getName());

        boolean exist = true;
        String newUsername = "";

        // Create username from email (adding number 0 - 100 at the end)
        // Check if new created username exists, if exists recreate
        while(exist){
            newUsername = customAbstractOAuth2UserInfo.getEmail().split("@")[0]
                    + new Random().nextInt(100);

            try {
                userService.findByUsername(newUsername);
            } catch (UsernameNotFoundException ignore){
                userDto.setUsername(newUsername);
                exist = false;
            }
        }
        userDto.setEmail(customAbstractOAuth2UserInfo.getEmail());

        userDto.setEnabled(true);

//        userDto.setImageUrl(customAbstractOAuth2UserInfo.getImageUrl()); // FUTURE IMPLEMENTATION

        return UserMapper.toDto(userService.register(userDto));
    }
}
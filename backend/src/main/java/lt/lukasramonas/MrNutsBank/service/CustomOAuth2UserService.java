package lt.lukasramonas.MrNutsBank.service;

import lt.lukasramonas.MrNutsBank.dto.RegisterDto;
import lt.lukasramonas.MrNutsBank.model.User;
import lt.lukasramonas.MrNutsBank.util.OAuth2Util;
import lt.lukasramonas.MrNutsBank.auth.common.CustomAbstractOAuth2UserInfo;
import lt.lukasramonas.MrNutsBank.util.exceptions.OAuth0ProviderNoEmailException;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserServiceImpl userService;

    public CustomOAuth2UserService(UserServiceImpl userService) {
        this.userService = userService;
    }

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

        // If email exists in db -> log in, otherwise -> register new user

        User user = userService.findByEmail(customAbstractOAuth2UserInfo.getEmail());

        if(user != null)
            return user;
        else return registerNewOAuthUser(customAbstractOAuth2UserInfo);
    }

    private User registerNewOAuthUser(CustomAbstractOAuth2UserInfo customAbstractOAuth2UserInfo) {
        RegisterDto registerDto = new RegisterDto();
        registerDto.setName(customAbstractOAuth2UserInfo.getName());

        registerDto.setEmail(customAbstractOAuth2UserInfo.getEmail());

//        userDto.setImageUrl(customAbstractOAuth2UserInfo.getImageUrl()); // FUTURE IMPLEMENTATION

        return userService.register(registerDto, true);
    }
}
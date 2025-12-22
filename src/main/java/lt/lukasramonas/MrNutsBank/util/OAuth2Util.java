package lt.lukasramonas.MrNutsBank.util;

import lt.lukasramonas.MrNutsBank.auth.common.CustomAbstractOAuth2UserInfo;
import lt.lukasramonas.MrNutsBank.auth.common.GithubCustomAbstractOAuth2UserInfo;
import lt.lukasramonas.MrNutsBank.auth.common.GoogleCustomAbstractOAuth2UserInfo;
import org.springframework.security.authentication.InternalAuthenticationServiceException;

import java.util.Map;

public class OAuth2Util {
    /**
     * Populate CustomAbstractOAuth2UserInfo for specific OAuthProvider
     */
    public static CustomAbstractOAuth2UserInfo getOAuth2UserInfo(String registrationId,
                                                                 Map<String, Object> attributes) {
        if (registrationId.equalsIgnoreCase("google")) {
            return new GoogleCustomAbstractOAuth2UserInfo(attributes);
        } else if (registrationId.equalsIgnoreCase("github")) {
            return new GithubCustomAbstractOAuth2UserInfo(attributes);
        } else {
            throw new InternalAuthenticationServiceException("Sorry! Login with " + registrationId + " is not supported yet.");
        }
    }
}
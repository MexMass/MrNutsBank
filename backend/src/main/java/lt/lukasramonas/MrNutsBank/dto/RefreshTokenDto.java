package lt.lukasramonas.MrNutsBank.dto;

import jakarta.validation.constraints.NotBlank;

public class RefreshTokenDto {

    private String jwtToken;

    @NotBlank(message = "Refresh token is mandatory")
    private String refreshToken;

    public RefreshTokenDto(String jwtToken, String refreshToken) {
        this.jwtToken = jwtToken;
        this.refreshToken = refreshToken;
    }

    public String getJwtToken() {
        return jwtToken;
    }

    public void setJwtToken(String jwtToken) {
        this.jwtToken = jwtToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}

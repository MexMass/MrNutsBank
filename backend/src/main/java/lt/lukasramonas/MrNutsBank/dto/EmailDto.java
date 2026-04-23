package lt.lukasramonas.MrNutsBank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class EmailDto {

    @NotBlank(message = "Email is mandatory")
    @Size(min = 12, max = 254)
    private String email;

    public String getEmail() {
        return email;
    }
}
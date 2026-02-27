package kz.enu.hotel.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Guest {
    private Long id;

    @NotBlank(message = "Аты-жөні бос болмауы керек")
    private String fullName;

    @NotBlank(message = "Email бос болмауы керек")
    @Email(message = "Email дұрыс форматта болуы керек")
    private String email;

    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Телефон нөмірі дұрыс форматта болуы керек")
    private String phoneNumber;

    private String passportNumber;
    private String address;
}
package kz.enu.hotel.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Room {
    private Long id;

    @NotBlank(message = "Бөлме нөмірі бос болмауы керек")
    private String roomNumber;

    @NotBlank(message = "Бөлме түрі бос болмауы керек")
    private String type; // "Single", "Double", "Suite"

    @NotNull(message = "Баға көрсетілуі керек")
    @Positive(message = "Баға оң сан болуы керек")
    private Double pricePerNight;

    private Boolean isAvailable = true;

    @Min(value = 1, message = "Бөлмеде кемінде 1 орын болуы керек")
    private Integer capacity;

    private String description;
}
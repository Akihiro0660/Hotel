package kz.enu.hotel.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Booking {
    private Long id;

    @NotNull(message = "Бөлме ID көрсетілуі керек")
    private Long roomId;

    @NotNull(message = "Қонақ ID көрсетілуі керек")
    private Long guestId;

    @NotNull(message = "Кіру күні көрсетілуі керек")
    @Future(message = "Кіру күні болашақта болуы керек")
    private LocalDate checkInDate;

    @NotNull(message = "Шығу күні көрсетілуі керек")
    @Future(message = "Шығу күні болашақта болуы керек")
    private LocalDate checkOutDate;

    private Double totalPrice;
    private String status; // "CONFIRMED", "CANCELLED", "COMPLETED"
    private LocalDate bookingDate;
}
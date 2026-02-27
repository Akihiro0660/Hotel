package kz.enu.hotel.service;

import kz.enu.hotel.model.Booking;
import kz.enu.hotel.model.Room;
import kz.enu.hotel.model.Guest;
import kz.enu.hotel.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class BookingService {
    private final List<Booking> bookings = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    private final RoomService roomService;
    private final GuestService guestService;

    public BookingService(RoomService roomService, GuestService guestService) {
        this.roomService = roomService;
        this.guestService = guestService;
    }

    public List<Booking> getAllBookings() {
        return new ArrayList<>(bookings);
    }

    public Booking getBookingById(Long id) {
        return bookings.stream()
                .filter(booking -> booking.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Брондау табылмады, ID: " + id));
    }

    public List<Booking> getBookingsByGuest(Long guestId) {
        guestService.getGuestById(guestId);

        return bookings.stream()
                .filter(booking -> booking.getGuestId().equals(guestId))
                .collect(Collectors.toList());
    }

    public List<Booking> getBookingsByRoom(Long roomId) {
        roomService.getRoomById(roomId);

        return bookings.stream()
                .filter(booking -> booking.getRoomId().equals(roomId))
                .collect(Collectors.toList());
    }

    public List<Booking> getActiveBookingsByDate(LocalDate date) {
        return bookings.stream()
                .filter(booking -> !booking.getCheckOutDate().isBefore(date) &&
                        !booking.getCheckInDate().isAfter(date) &&
                        "CONFIRMED".equals(booking.getStatus()))
                .collect(Collectors.toList());
    }

    public Booking createBooking(Long roomId, Long guestId, LocalDate checkIn, LocalDate checkOut) {
        Room room = roomService.getRoomById(roomId);
        Guest guest = guestService.getGuestById(guestId);

        if (checkIn.isAfter(checkOut) || checkIn.isEqual(checkOut)) {
            throw new RuntimeException("Шығу күні кіру күнінен кейін болуы керек");
        }

        if (!isRoomAvailable(roomId, checkIn, checkOut)) {
            throw new RuntimeException("Бөлме бұл күндері бос емес");
        }

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        double totalPrice = nights * room.getPricePerNight();

        Booking booking = new Booking();
        booking.setId(idGenerator.getAndIncrement());
        booking.setRoomId(roomId);
        booking.setGuestId(guestId);
        booking.setCheckInDate(checkIn);
        booking.setCheckOutDate(checkOut);
        booking.setTotalPrice(totalPrice);
        booking.setStatus("CONFIRMED");
        booking.setBookingDate(LocalDate.now());

        bookings.add(booking);

        return booking;
    }

    private boolean isRoomAvailable(Long roomId, LocalDate checkIn, LocalDate checkOut) {
        List<Booking> roomBookings = getBookingsByRoom(roomId).stream()
                .filter(b -> "CONFIRMED".equals(b.getStatus()))
                .collect(Collectors.toList());

        for (Booking booking : roomBookings) {
            if (!(checkOut.isBefore(booking.getCheckInDate()) ||
                    checkIn.isAfter(booking.getCheckOutDate()))) {
                return false;
            }
        }
        return true;
    }

    public Booking cancelBooking(Long id) {
        Booking booking = getBookingById(id);
        booking.setStatus("CANCELLED");
        return booking;
    }

    public Booking updateBooking(Long id, LocalDate newCheckIn, LocalDate newCheckOut) {
        Booking booking = getBookingById(id);

        if (!"CONFIRMED".equals(booking.getStatus())) {
            throw new RuntimeException("Тек CONFIRMED статусындағы брондауларды өзгертуге болады");
        }

        if (newCheckIn.isAfter(newCheckOut) || newCheckIn.isEqual(newCheckOut)) {
            throw new RuntimeException("Шығу күні кіру күнінен кейін болуы керек");
        }

        List<Booking> otherBookings = bookings.stream()
                .filter(b -> b.getRoomId().equals(booking.getRoomId()) &&
                        !b.getId().equals(id) &&
                        "CONFIRMED".equals(b.getStatus()))
                .collect(Collectors.toList());

        for (Booking b : otherBookings) {
            if (!(newCheckOut.isBefore(b.getCheckInDate()) ||
                    newCheckIn.isAfter(b.getCheckOutDate()))) {
                throw new RuntimeException("Жаңа күндер бос емес");
            }
        }

        Room room = roomService.getRoomById(booking.getRoomId());
        long nights = ChronoUnit.DAYS.between(newCheckIn, newCheckOut);
        double newTotalPrice = nights * room.getPricePerNight();

        booking.setCheckInDate(newCheckIn);
        booking.setCheckOutDate(newCheckOut);
        booking.setTotalPrice(newTotalPrice);

        return booking;
    }
}
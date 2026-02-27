package kz.enu.hotel.service;

import kz.enu.hotel.model.Guest;
import kz.enu.hotel.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class GuestService {
    private final List<Guest> guests = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public List<Guest> getAllGuests() {
        return new ArrayList<>(guests);
    }

    public Guest getGuestById(Long id) {
        return guests.stream()
                .filter(guest -> guest.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Қонақ табылмады, ID: " + id));
    }

    public Guest getGuestByEmail(String email) {
        return guests.stream()
                .filter(guest -> guest.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElse(null);
    }

    public Guest addGuest(Guest guest) {
        if (getGuestByEmail(guest.getEmail()) != null) {
            throw new RuntimeException("Бұл email адрес тіркелген: " + guest.getEmail());
        }
        guest.setId(idGenerator.getAndIncrement());
        guests.add(guest);
        return guest;
    }

    public Guest updateGuest(Long id, Guest guestDetails) {
        Guest guest = getGuestById(id);
        guest.setFullName(guestDetails.getFullName());
        guest.setPhoneNumber(guestDetails.getPhoneNumber());
        guest.setPassportNumber(guestDetails.getPassportNumber());
        guest.setAddress(guestDetails.getAddress());

        if (!guest.getEmail().equals(guestDetails.getEmail())) {
            if (getGuestByEmail(guestDetails.getEmail()) != null) {
                throw new RuntimeException("Бұл email адрес басқа қонақта тіркелген: " + guestDetails.getEmail());
            }
            guest.setEmail(guestDetails.getEmail());
        }

        return guest;
    }

    public void deleteGuest(Long id) {
        Guest guest = getGuestById(id);
        guests.remove(guest);
    }
}
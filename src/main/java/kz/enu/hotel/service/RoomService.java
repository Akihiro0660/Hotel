package kz.enu.hotel.service;

import kz.enu.hotel.model.Room;
import kz.enu.hotel.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class RoomService {
    private final List<Room> rooms = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public RoomService() {
        initDemoData();
    }

    private void initDemoData() {
        Room room1 = new Room();
        room1.setId(idGenerator.getAndIncrement());
        room1.setRoomNumber("101");
        room1.setType("Single");
        room1.setPricePerNight(50.0);
        room1.setIsAvailable(true);
        room1.setCapacity(1);
        room1.setDescription("Теңіз көрінісі");
        rooms.add(room1);

        Room room2 = new Room();
        room2.setId(idGenerator.getAndIncrement());
        room2.setRoomNumber("102");
        room2.setType("Single");
        room2.setPricePerNight(50.0);
        room2.setIsAvailable(true);
        room2.setCapacity(1);
        room2.setDescription("Қала көрінісі");
        rooms.add(room2);

        Room room3 = new Room();
        room3.setId(idGenerator.getAndIncrement());
        room3.setRoomNumber("201");
        room3.setType("Double");
        room3.setPricePerNight(80.0);
        room3.setIsAvailable(true);
        room3.setCapacity(2);
        room3.setDescription("Екі бөлек төсек");
        rooms.add(room3);

        Room room4 = new Room();
        room4.setId(idGenerator.getAndIncrement());
        room4.setRoomNumber("301");
        room4.setType("Suite");
        room4.setPricePerNight(150.0);
        room4.setIsAvailable(true);
        room4.setCapacity(4);
        room4.setDescription("Люкс, джакузи");
        rooms.add(room4);
    }

    public List<Room> getAllRooms() {
        return new ArrayList<>(rooms);
    }

    public Room getRoomById(Long id) {
        return rooms.stream()
                .filter(room -> room.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Бөлме табылмады, ID: " + id));
    }

    public List<Room> getAvailableRooms() {
        return rooms.stream()
                .filter(Room::getIsAvailable)
                .collect(Collectors.toList());
    }

    public List<Room> getRoomsByType(String type) {
        return rooms.stream()
                .filter(room -> room.getType().equalsIgnoreCase(type))
                .collect(Collectors.toList());
    }

    public Room addRoom(Room room) {
        room.setId(idGenerator.getAndIncrement());
        room.setIsAvailable(true);
        rooms.add(room);
        return room;
    }

    public Room updateRoom(Long id, Room roomDetails) {
        Room room = getRoomById(id);
        room.setRoomNumber(roomDetails.getRoomNumber());
        room.setType(roomDetails.getType());
        room.setPricePerNight(roomDetails.getPricePerNight());
        room.setCapacity(roomDetails.getCapacity());
        room.setDescription(roomDetails.getDescription());
        return room;
    }

    public void deleteRoom(Long id) {
        Room room = getRoomById(id);
        rooms.remove(room);
    }

    public Room setRoomAvailability(Long id, boolean isAvailable) {
        Room room = getRoomById(id);
        room.setIsAvailable(isAvailable);
        return room;
    }
}
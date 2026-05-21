package service;

import model.Customer;
import model.IRoom;
import model.Reservation;

import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ReservationService {
    private static final ReservationService INSTANCE = new ReservationService();

    private final Map<String, IRoom> rooms = new HashMap<>();
    private final Set<Reservation> reservations = new HashSet<>();

    private ReservationService() {}

    public static ReservationService getInstance() {
        return INSTANCE;
    }

    public void addRoom(IRoom room) {
        rooms.put(room.getRoomNumber(), room);
    }

    public IRoom getARoom(String roomId) {
        return rooms.get(roomId);
    }

    public Collection<IRoom> getAllRooms() {
        return rooms.values();
    }

    public Reservation reserveARoom(Customer customer, IRoom room, Date checkInDate, Date checkOutDate) {
        for (Reservation existing : reservations) {
            if (existing.getRoom().equals(room) && hasDateConflict(existing, checkInDate, checkOutDate)) {
                throw new IllegalStateException(
                        "Room " + room.getRoomNumber() + " is already booked for those dates."
                );
            }
        }

        Reservation reservation = new Reservation(customer, room, checkInDate, checkOutDate);
        reservations.add(reservation);
        return reservation;
    }

    public Collection<IRoom> findRooms(Date checkInDate, Date checkOutDate) {
        Set<IRoom> availableRooms = new HashSet<>(rooms.values());

        for (Reservation reservation : reservations) {
            if (hasDateConflict(reservation, checkInDate, checkOutDate)) {
                availableRooms.remove(reservation.getRoom());
            }
        }
        return availableRooms;
    }

    public Collection<Reservation> getCustomersReservation(Customer customer) {
        Set<Reservation> customerReservations = new HashSet<>();
        for (Reservation reservation : reservations) {
            if (reservation.getCustomer().equals(customer)) {
                customerReservations.add(reservation);
            }
        }
        return customerReservations;
    }

    public void printAllReservation() {
        if (reservations.isEmpty()) {
            System.out.println("No reservations found in the system.");
        } else {
            for (Reservation reservation : reservations) {
                System.out.println(reservation);
                System.out.println("-----------------------------------");
            }
        }
    }

    private boolean hasDateConflict(Reservation reservation, Date checkIn, Date checkOut) {
        return checkIn.before(reservation.getCheckOutDate()) && checkOut.after(reservation.getCheckInDate());
    }
}
package ui;

import api.HotelResource;
import model.IRoom;
import model.Reservation;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.Scanner;

public class MainMenu {
    private static final HotelResource hotelResource = HotelResource.getInstance();
    private static final Scanner scanner = new Scanner(System.in);
    private static final String DATE_FORMAT = "MM/dd/yyyy";

    public static Scanner getScanner() {
        return scanner;
    }

    public static void main(String[] args) {
        boolean keepRunning = true;
        while (keepRunning) {
            try {
                System.out.println("\n===================================");
                System.out.println("HOTEL RESERVATION APPLICATION");
                System.out.println("===================================");
                System.out.println("1. Find and reserve a room");
                System.out.println("2. See my reservations");
                System.out.println("3. Create an account");
                System.out.println("4. Admin");
                System.out.println("5. Exit");
                System.out.println("-----------------------------------");
                System.out.print("Please select a number option: ");

                String input = scanner.nextLine().trim();
                switch (input) {
                    case "1":
                        findAndReserveRoom();
                        break;
                    case "2":
                        seeMyReservations();
                        break;
                    case "3":
                        createAccount();
                        break;
                    case "4":
                        AdminMenu.displayMenu();
                        break;
                    case "5":
                        System.out.println("Thank you for using our system. Exiting application...");
                        keepRunning = false;
                        break;
                    default:
                        System.out.println("Invalid option selection. Choose between 1 and 5.");
                }
            } catch (IllegalStateException e) {
                System.out.println("Reservation Error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected system error encountered — please restart: " + e.getLocalizedMessage());
                e.printStackTrace();
            }
        }
        scanner.close();
    }

    private static void findAndReserveRoom() {
        SimpleDateFormat formatter = new SimpleDateFormat(DATE_FORMAT);
        formatter.setLenient(false);

        Date checkIn = null;
        while (checkIn == null) {
            System.out.print("Enter Check-In Date (MM/dd/yyyy): ");
            try {
                checkIn = formatter.parse(scanner.nextLine().trim());
                if (checkIn.before(getTodayWithoutTime())) {
                    System.out.println("Past dates are not allowed.");
                    checkIn = null;
                }
            } catch (ParseException e) {
                System.out.println("Invalid date format parsed. Use MM/dd/yyyy layout.");
            }
        }

        Date checkOut = null;
        while (checkOut == null) {
            System.out.print("Enter Check-Out Date (MM/dd/yyyy): ");
            try {
                checkOut = formatter.parse(scanner.nextLine().trim());
                if (!checkOut.after(checkIn)) {
                    System.out.println("Check-out date must be strictly after check-in date.");
                    checkOut = null;
                }
            } catch (ParseException e) {
                System.out.println("Invalid date format parsed. Use MM/dd/yyyy layout.");
            }
        }

        Collection<IRoom> availableRooms = hotelResource.findARoom(checkIn, checkOut);

        if (availableRooms.isEmpty()) {
            System.out.println("No matching rooms found for chosen calendar parameters.");
            System.out.println("Searching for alternative options (+7 days shift configuration)...");

            Date alternateCheckIn = addDays(checkIn, 7);
            Date alternateCheckOut = addDays(checkOut, 7);
            availableRooms = hotelResource.findARoom(alternateCheckIn, alternateCheckOut);

            if (availableRooms.isEmpty()) {
                System.out.println("No recommended rooms found on alternative dates either.");
                return;
            } else {
                System.out.println("Found available rooms for alternative dates: "
                        + formatter.format(alternateCheckIn) + " - " + formatter.format(alternateCheckOut));
                checkIn = alternateCheckIn;
                checkOut = alternateCheckOut;
            }
        }

        System.out.println("\n== Available Rooms == ");
        for (IRoom room : availableRooms) {
            System.out.println(room);
        }

        System.out.print("\nWould you like to book a room? (Y/N): ");
        String wantToBook = scanner.nextLine().trim().toLowerCase();
        if (!"y".equals(wantToBook)) {
            return;
        }

        System.out.print("Do you have an account with us? (Y/N): ");
        String hasAccount = scanner.nextLine().trim().toLowerCase();
        String email;
        if ("y".equals(hasAccount)) {
            System.out.print("Enter your email address: ");
            email = scanner.nextLine().trim();
        } else {
            System.out.println("Please create an account first.");
            createAccount();
            return;
        }

        if (hotelResource.getCustomer(email) == null) {
            System.out.println("Account not found with provided email credentials.");
            return;
        }

        System.out.print("Enter the room number you want to reserve: ");
        String roomNumber = scanner.nextLine().trim();
        IRoom selectedRoom = hotelResource.getRoom(roomNumber);

        if (selectedRoom == null || !availableRooms.contains(selectedRoom)) {
            System.out.println("That room is unavailable or does not exist.");
            return;
        }

        Reservation reservation = hotelResource.bookARoom(email, selectedRoom, checkIn, checkOut);
        System.out.println("\nReservation confirmed successfully!");
        System.out.println(reservation);
    }

    private static void seeMyReservations() {
        System.out.print("Enter your customer email: ");
        String email = scanner.nextLine().trim();
        Collection<Reservation> reservations = hotelResource.getCustomersReservations(email);

        if (reservations.isEmpty()) {
            System.out.println("No active bookings indexed for account record: " + email);
        } else {
            System.out.println("\nYour Bookings:");
            for (Reservation res : reservations) {
                System.out.println(res);
                System.out.println("-----------------------------------");
            }
        }
    }

    private static void createAccount() {
        System.out.print("Enter Email (name@domain.com): ");
        String email = scanner.nextLine().trim();
        System.out.print("First Name: ");
        String firstName = scanner.nextLine().trim();
        System.out.print("Last Name: ");
        String lastName = scanner.nextLine().trim();

        try {
            hotelResource.createACustomer(email, firstName, lastName);
            System.out.println("Customer Profile Engine generated successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Failed to build customer profile: " + e.getLocalizedMessage());
        }
    }

    private static Date addDays(Date date, int days) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DATE, days);
        return cal.getTime();
    }

    private static Date getTodayWithoutTime() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }
}
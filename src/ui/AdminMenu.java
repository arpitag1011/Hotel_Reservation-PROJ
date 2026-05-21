package ui;

import api.AdminResource;
import model.Customer;
import model.IRoom;
import model.Room;
import model.FreeRoom;
import model.RoomType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Scanner;

public class AdminMenu {
    private static final AdminResource adminResource = AdminResource.getInstance();

    public static void displayMenu() {
        Scanner scanner = MainMenu.getScanner();
        boolean keepRunning = true;

        while (keepRunning) {
            try {
                System.out.println("\n-----------------------------------");
                System.out.println("Admin Menu");
                System.out.println("-----------------------------------");
                System.out.println("1. See all Customers");
                System.out.println("2. See all Rooms");
                System.out.println("3. See all Reservations");
                System.out.println("4. Add a Room");
                System.out.println("5. Back to Main Menu");
                System.out.println("-----------------------------------");
                System.out.print("Please select a number option: ");

                String input = scanner.nextLine().trim();
                switch (input) {
                    case "1":
                        seeAllCustomers();
                        break;
                    case "2":
                        seeAllRooms();
                        break;
                    case "3":
                        seeAllReservations();
                        break;
                    case "4":
                        addARoom(scanner);
                        break;
                    case "5":
                        keepRunning = false;
                        break;
                    default:
                        System.out.println("Invalid input. Please enter a number between 1 and 5.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid admin input: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected admin runtime error: " + e.getLocalizedMessage());
                e.printStackTrace();
            }
        }
    }

    private static void seeAllCustomers() {
        Collection<Customer> customers = adminResource.getAllCustomers();
        if (customers.isEmpty()) {
            System.out.println("No customers found in the system.");
        } else {
            for (Customer customer : customers) {
                System.out.println(customer);
            }
        }
    }

    private static void seeAllRooms() {
        Collection<IRoom> rooms = adminResource.getAllRooms();
        if (rooms.isEmpty()) {
            System.out.println("No rooms found in the system.");
        } else {
            for (IRoom room : rooms) {
                System.out.println(room);
            }
        }
    }

    private static void seeAllReservations() {
        adminResource.displayAllReservations();
    }

    private static void addARoom(Scanner scanner) {
        List<IRoom> roomsToAdd = new ArrayList<>();
        boolean addingRooms = true;

        while (addingRooms) {
            System.out.print("Enter room number: ");
            String roomNumber = scanner.nextLine().trim();
            if (roomNumber.isEmpty()) {
                System.out.println("Room number cannot be empty.");
                continue;
            }

            double price = -1;
            while (price < 0) {
                System.out.print("Enter price per night: ");
                try {
                    price = Double.parseDouble(scanner.nextLine().trim());
                    if (price < 0) {
                        System.out.println("Price cannot be negative.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid numeric input. Please enter a valid room price.");
                }
            }

            RoomType roomType = null;
            while (roomType == null) {
                System.out.print("Enter room type (1 for SINGLE, 2 for DOUBLE): ");
                String typeInput = scanner.nextLine().trim();
                if ("1".equals(typeInput)) {
                    roomType = RoomType.SINGLE;
                } else if ("2".equals(typeInput)) {
                    roomType = RoomType.DOUBLE;
                } else {
                    System.out.println("Invalid choice. Enter 1 or 2.");
                }
            }

            IRoom room;
            if (price == 0.0) {
                room = new FreeRoom(roomNumber, roomType);
            } else {
                room = new Room(roomNumber, price, roomType);
            }
            roomsToAdd.add(room);

            System.out.print("Would you like to add another room? (Y/N): ");
            String choice = scanner.nextLine().trim().toLowerCase();
            if (!"y".equals(choice)) {
                addingRooms = false;
            }
        }

        adminResource.addRoom(roomsToAdd);
        System.out.println("Rooms successfully synchronized to the data engine.");
    }
}
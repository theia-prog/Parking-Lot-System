package View;

import DAOs.ParkingDataFile;
import Exceptions.DuplicatedItemException;
import Exceptions.InvalidPlateException;
import Exceptions.InvalidTimeException;
import Models.ParkingLot;
import Models.ParkingTicket;
import Models.Vehicle;

import java.io.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.InputMismatchException;
import java.util.Scanner;

public class ConsoleMenu {
    private final ParkingLot lot;
    private final ParkingDataFile dataFile;
    private final Scanner input = new Scanner(System.in);

    public ConsoleMenu(ParkingLot lot, ParkingDataFile dataFile) {
        this.lot = lot;
        this.dataFile = dataFile;
    }

    public void run() {
        while (true) {
            System.out.println("========== CONDOMINIUM PARKING SYSTEM ==========");
            System.out.println("1. Guard Menu");
            System.out.println("0. Exit");
            System.out.println("-----------------------------------------------");
            int choice = readInt("Choose an option: ");
            switch (choice) {
                case 1:
                    guardMenu();
                    break;
                case 0:
                    dataFile.save(lot);
                    System.out.println("Goodbye.");
                    return;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    private void guardMenu() {
        while (true) {
            System.out.println();
            System.out.println("========== GUARD MENU ==========");
            System.out.println("1. Register Entering Vehicle");
            System.out.println("2. Record Vehicle Exit");
            System.out.println("3. View Parked Vehicles");
            System.out.println("4. Search by Plate Number");
            System.out.println("5. Daily Summary Report");
            System.out.println("0. Back");
            System.out.println("--------------------------------");
            int choice = readInt("Choose an option: ");
            switch (choice) {
                case 1: registerVehicle(); break;
                case 2: recordExit(); break;
                case 3: System.out.print(lot.generateReport()); break;
                case 4: searchPlate(); break;
                case 5: dailySummary(); break;
                case 0: return;
                default: System.out.println("Invalid option. Try again.");
            }
        }
    }

    private void registerVehicle() {
        try {
            String plate = Vehicle.validatePlate(readLine("Enter plate number: "));

            if (lot.findByPlate(plate) != null)
              throw new DuplicatedItemException("This vehicle already existed!");

            System.out.println("Vehicle type:\n1. Car\n2. Motorcycle\n3. Truck");
            int choice = readInt("Choose type: ");
            String type;
            switch (choice) {
                case 1: type = "Car";
                    break;
                case 2: type = "Motorcycle";
                    break;
                case 3: type = "Truck";
                    break;

                default:
                    System.out.println("Invalid vehicle type.");
                    return;
            }
            LocalDateTime entry = readTime("Enter entry time");
            ParkingTicket ticket = lot.enterVehicle(Vehicle.create(type, plate), entry);
            System.out.println("Ticket issued: " + ticket.getTicketId() + " (" + type + ")");
            dataFile.save(lot); //save right away
        } catch (InvalidPlateException | InvalidTimeException | IllegalArgumentException | DuplicatedItemException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void recordExit() {
        try {
            String plate = Vehicle.validatePlate(readLine("Enter plate number: "));

            boolean hasHistory = false;

            for (ParkingTicket item : lot.getHistory())
                if (item.getVehicle().getPlateNumber().equalsIgnoreCase(plate)) {
                    hasHistory = true;
                    break;
                }

            if (lot.findByPlate(plate) == null) {
                if (hasHistory)
                    throw new DuplicatedItemException("This vehicle already exited!");
                throw new InvalidPlateException("No parked vehicle with plate " + plate + ".");
            }

            LocalDateTime exit = readTime("Enter exit time");
            double fee = lot.exitVehicle(plate, exit);
            System.out.printf("Amount due: %.2f%n", fee);
            System.out.println("Fee collected at gate. Ticket closed.");
            dataFile.save(lot);
        } catch (InvalidPlateException | InvalidTimeException | DuplicatedItemException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void searchPlate() {
        String plate = readLine("Enter plate number: ");
        ParkingTicket t = lot.findByPlate(plate);
        if (t == null) {
            System.out.println("No parked vehicle with plate " + plate.toUpperCase() + ".");
        } else {
            System.out.println(t.getVehicle().getVehicleType() + " " + t.getVehicle().getPlateNumber()
                    + " entered at " + t.getEntryTime());
        }
    }

    //print summary and saves it to text file
    private void dailySummary() {
        LocalDate today = LocalDate.now();
        String text = lot.dailySummary(today);
        System.out.print(text);

        String fileName = "daily_summary_" + today + ".txt";
        PrintWriter out = null;
        try {
            out = new PrintWriter(new FileWriter(fileName));
            out.print(text);
            System.out.println("Summary saved to " + fileName + " (ready to print).");
        } catch (IOException e) {
            System.out.println("Could not save summary: " + e.getMessage());
        } finally {
            if (out != null) {
                out.close();
            }
        }
    }

    //read number then non-numeric entry raises InputMismatchException
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = input.nextInt();
                input.nextLine();
                return value;
            } catch (InputMismatchException e) {
                input.nextLine();
                System.out.println("Please enter a number from the menu.");
            }
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    //blank input means the computer clock, otherwise the time must be military time [HH:mm]
    private LocalDateTime readTime(String label) throws InvalidTimeException {
        String raw = readLine(label + " HH:mm [military time],\nblank for time now [computer clock]): ");
        if (raw.isEmpty()) {
            return LocalDateTime.now();
        }
        try {
            LocalTime time = LocalTime.parse(raw);
            return LocalDate.now().atTime(time);
        } catch (DateTimeParseException e) {
            throw new InvalidTimeException("Invalid time: " + raw + ". Use HH:mm, for example 14:40.");
        }
    }
}

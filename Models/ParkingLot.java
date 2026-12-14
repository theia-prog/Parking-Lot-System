package Models;

import Exceptions.*;
import Interface.Reportable;

import java.time.*;
import java.util.*;

public class ParkingLot implements Reportable {
    private final List<ParkingTicket> activeTickets = new ArrayList<>();
    private final List<ParkingTicket> history = new ArrayList<>();

    //enter vehicle that has already been created
    public ParkingTicket enterVehicle(Vehicle v, LocalDateTime entry) throws InvalidPlateException {
        if (findByPlate(v.getPlateNumber()) != null) {
            throw new InvalidPlateException("Vehicle " + v.getPlateNumber() + " is already inside.");
        }
        ParkingTicket t = new ParkingTicket(v, entry);
        activeTickets.add(t);
        return t;
    }

    //build vehicle from a plate and a type name then enter = enter entry vehicle
    public ParkingTicket enterVehicle(String plate, String type, LocalDateTime entry)
            throws InvalidPlateException {
        return enterVehicle(Vehicle.create(type, plate), entry);
    }

    //close vehicle ticket and returns the fee to collect at gate = enter exit vehicle
    public double exitVehicle(String plate, LocalDateTime exit) throws InvalidPlateException, InvalidTimeException {
        ParkingTicket t = findByPlate(plate);

        if (t == null)
            throw new InvalidPlateException("No parked vehicle with plate " + plate.trim().toUpperCase() + ".");

        t.close(exit);

        activeTickets.remove(t);
        history.add(t);
        return t.getAmountPaid();
    }

    public ParkingTicket findByPlate(String plate) {
        if (plate == null) {
            return null;
        }
        String p = plate.trim().toUpperCase();
        for (ParkingTicket t : activeTickets) {
            if (t.getVehicle().getPlateNumber().equals(p)) {
                return t;
            }
        }
        return null;
    }

    //loading saved records = daily summary
    public void restore(ParkingTicket t) {
        if (t.isActive()) {
            activeTickets.add(t);
        } else {
            history.add(t);
        }
    }

    public List<ParkingTicket> getActiveTickets() {
        return Collections.unmodifiableList(activeTickets);
    }

    public List<ParkingTicket> getHistory() {
        return Collections.unmodifiableList(history);
    }

    //report of vehicles currently parked = view parked vehicles
    @Override
    public String generateReport() {
        if (activeTickets.isEmpty()) {
            return "No vehicles are currently parked.\n";
        }
        StringBuilder sb = new StringBuilder();
        System.out.println("==================================");
        sb.append(String.format("%-12s %-12s %s%n", "PLATE", "TYPE", "ENTRY TIME"));
        int cars = 0, motorcycles = 0, trucks = 0;
        for (ParkingTicket t : activeTickets) {
            Vehicle v = t.getVehicle();
            sb.append(String.format("%-12s %-12s %s%n",
                    v.getPlateNumber(), v.getVehicleType(), t.getEntryTime()));
            if (v instanceof Car) {
                cars++;
            } else if (v instanceof Motorcycle) {
                motorcycles++;
            } else if (v instanceof Truck) {
                trucks++;
            }
        }
        sb.append(String.format("Parked now: %d car(s), %d motorcycle(s), %d truck(s)%n",
                cars, motorcycles, trucks));
        return sb.toString();
    }

    //completed transactions for one day = daily summary
    public String dailySummary(LocalDate day) {
        int cars = 0, motorcycles = 0, trucks = 0;
        double total = 0;
        for (ParkingTicket t : history) {
            if (t.getExitTime() == null || !t.getExitTime().toLocalDate().equals(day)) {
                continue;
            }
            Vehicle v = t.getVehicle();
            if (v instanceof Car) {
                cars++;
            } else if (v instanceof Motorcycle) {
                motorcycles++;
            } else if (v instanceof Truck) {
                trucks++;
            }
            total += t.getAmountPaid();
        }
        return String.format(
                "DAILY SUMMARY - %s%nCars served: %d%nMotorcycles served: %d%nTrucks served: %d%nTotal fees collected: %.2f%n",
                day, cars, motorcycles, trucks, total);
    }
}

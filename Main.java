import DAOs.ParkingDataFile;
import View.ConsoleMenu;
import Models.ParkingLot;

// Entry point of the program.
public class Main {
    public static void main(String[] args) {
        ParkingLot lot = new ParkingLot();
        ParkingDataFile dataFile = new ParkingDataFile("parking_data.txt");
        dataFile.load(lot);
        new ConsoleMenu(lot, dataFile).run();
    }
}

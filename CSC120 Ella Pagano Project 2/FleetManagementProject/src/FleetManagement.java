import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Scanner;
//=================================================================================================
/**
 * The Fleet Management System for the Coconut Grove Sailing Club.
 * On an initializing run the fleet is read from the CSV file named on the
 * command line; otherwise it is read from FleetData.db. The user then works
 * through a menu, and on exit the fleet is saved to FleetData.db.
 * This is the only class that reads the keyboard, and it holds all the file
 * handling methods.
 *
 * @author Ella Pagano
 * @version 1.0
 */
public class FleetManagement {
//-------------------------------------------------------------------------------------------------
    /** The file the fleet is serialized to and read back from. */
    private static final String DB_FILE_NAME = "FleetData.db";
    /** The menu prompt. */
    private static final String MENU = "(P)rint, (A)dd, (R)emove, (E)xpense, e(X)it";
    /** The keyboard, the only Scanner in the program. */
    private static final Scanner keyboard = new Scanner(System.in);
//-------------------------------------------------------------------------------------------------
    /**
     * Runs the Fleet Management System.
     *
     * @param args optionally, the name of a CSV file to initialize the fleet from
     */
    public static void main(String[] args) {

        Fleet fleet;

        System.out.println("Welcome to the Fleet Management System");
        System.out.println("--------------------------------------");
        System.out.println();

//----A command line argument means an initializing run from a CSV file
        if (args.length > 0) {
            fleet = loadFromCSV(args[0]);
        } else {
            fleet = loadFromDB();
        }

        if (fleet != null) {
            runMenu(fleet);
            saveToDB(fleet);
            System.out.println("Exiting the Fleet Management System");
        }
    }
//-------------------------------------------------------------------------------------------------
    /**
     * Repeatedly offers the menu and carries out the chosen option until the
     * user chooses to exit. Options are accepted in upper or lower case.
     *
     * @param fleet the fleet being managed
     */
    private static void runMenu(Fleet fleet) {

        String input;
        char choice;

        do {
//----Upper case the input so that options are accepted in either case
            input = prompt(MENU).trim().toUpperCase();
            if (input.isEmpty()) {
                choice = ' ';
            } else {
                choice = input.charAt(0);
            }
            switch (choice) {
                case 'P':
                    System.out.println();
                    fleet.printReport();
                    System.out.println();
                    break;
                case 'A':
                    addBoat(fleet);
                    System.out.println();
                    break;
                case 'R':
                    removeBoat(fleet);
                    System.out.println();
                    break;
                case 'E':
                    requestExpense(fleet);
                    System.out.println();
                    break;
                case 'X':
                    System.out.println();
                    break;
                default:
                    System.out.println("Invalid menu option, try again");
                    break;
            }
        } while (choice != 'X');
    }
//-------------------------------------------------------------------------------------------------
    /**
     * Asks the user for a boat in CSV form and adds it to the fleet.
     *
     * @param fleet the fleet to add to
     */
    private static void addBoat(Fleet fleet) {

        String csvLine;

        csvLine = prompt("Please enter the new boat CSV data");
        fleet.addBoat(parseBoat(csvLine));
    }
//-------------------------------------------------------------------------------------------------
    /**
     * Asks the user for a boat name and removes that boat from the fleet.
     *
     * @param fleet the fleet to remove from
     */
    private static void removeBoat(Fleet fleet) {

        String name;

        name = prompt("Which boat do you want to remove?");
        if (!fleet.removeBoat(name)) {
            System.out.println("Cannot find boat " + name);
        }
    }
//-------------------------------------------------------------------------------------------------
    /**
     * Asks the user which boat to spend on and how much, and reports whether
     * the Commodore's policy permits the expense.
     *
     * @param fleet the fleet containing the boat
     */
    private static void requestExpense(Fleet fleet) {

        String name;
        Boat boat;
        double amount;

        name = prompt("Which boat do you want to spend on?");
        boat = fleet.findBoat(name);
        if (boat == null) {
            System.out.println("Cannot find boat " + name);
        } else {
//----The boat checks the Commodore's policy before recording the expense
            amount = Double.parseDouble(prompt("How much do you want to spend?").trim());
            if (boat.spend(amount)) {
                System.out.printf("Expense authorized, $%.2f spent.\n",boat.getExpenses());
            } else {
                System.out.printf("Expense not permitted, only $%.2f left to spend.\n",
                        boat.getRemainingBudget());
            }
        }
    }
//-------------------------------------------------------------------------------------------------
    /**
     * Prints a prompt with its colon aligned with the menu, and reads a line.
     *
     * @param label the text of the prompt
     * @return the line the user typed
     */
    private static String prompt(String label) {

        System.out.printf("%-44s: ",label);
        return(keyboard.nextLine());
    }
//-------------------------------------------------------------------------------------------------
    /**
     * Builds a boat from one line of CSV data in the form
     * TYPE,Name,Year,Make,Length,Price.
     *
     * @param csvLine the CSV data
     * @return the new boat, with no expenses
     */
    private static Boat parseBoat(String csvLine) {

        String[] fields;

//----Fields are TYPE,Name,Year,Make,Length,Price
        fields = csvLine.split(",");
        return(new Boat(BoatType.valueOf(fields[0].trim().toUpperCase()),fields[1].trim(),
                Short.parseShort(fields[2].trim()),fields[3].trim(),Byte.parseByte(fields[4].trim()),
                Double.parseDouble(fields[5].trim())));
    }
//-------------------------------------------------------------------------------------------------
    /**
     * Reads a fleet from a CSV file, one boat per line. Blank lines are skipped.
     *
     * @param fileName the CSV file to read
     * @return the fleet, or null if the file could not be read
     */
    private static Fleet loadFromCSV(String fileName) {

        Fleet fleet;
        BufferedReader reader = null;
        String line;

        fleet = new Fleet();
        try {
            reader = new BufferedReader(new FileReader(fileName));
//----Each non-blank line of the file is one boat
            line = reader.readLine();
            while (line != null) {
                if (!line.isBlank()) {
                    fleet.addBoat(parseBoat(line));
                }
                line = reader.readLine();
            }
        } catch (IOException exception) {
            System.out.println("Error reading " + fileName + ": " + exception.getMessage());
            fleet = null;
        } finally {
//----Close the file even if an exception occurred
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException exception) {
                    System.out.println("Error closing " + fileName + ": " +
                            exception.getMessage());
                }
            }
        }
        return(fleet);
    }
//-------------------------------------------------------------------------------------------------
    /**
     * Reads the serialized fleet from FleetData.db.
     *
     * @return the fleet, or null if the file could not be read
     */
    private static Fleet loadFromDB() {

        Fleet fleet;
        ObjectInputStream input = null;

        try {
            input = new ObjectInputStream(new FileInputStream(DB_FILE_NAME));
//----The whole fleet, with all its boats, is read back in one shot
            fleet = (Fleet)input.readObject();
        } catch (IOException | ClassNotFoundException exception) {
            System.out.println("Error reading " + DB_FILE_NAME + ": " +
                    exception.getMessage());
            fleet = null;
        } finally {
//----Close the file even if an exception occurred
            if (input != null) {
                try {
                    input.close();
                } catch (IOException exception) {
                    System.out.println("Error closing " + DB_FILE_NAME + ": " +
                            exception.getMessage());
                }
            }
        }
        return(fleet);
    }
//-------------------------------------------------------------------------------------------------
    /**
     * Writes the fleet in serialized form to FleetData.db.
     *
     * @param fleet the fleet to save
     */
    private static void saveToDB(Fleet fleet) {

        ObjectOutputStream output = null;

        try {
            output = new ObjectOutputStream(new FileOutputStream(DB_FILE_NAME));
//----Writing the fleet also writes every boat it refers to, in one shot
            output.writeObject(fleet);
        } catch (IOException exception) {
            System.out.println("Error writing " + DB_FILE_NAME + ": " +
                    exception.getMessage());
        } finally {
//----Close the file even if an exception occurred
            if (output != null) {
                try {
                    output.close();
                } catch (IOException exception) {
                    System.out.println("Error closing " + DB_FILE_NAME + ": " +
                            exception.getMessage());
                }
            }
        }
    }
//-------------------------------------------------------------------------------------------------
}
//=================================================================================================




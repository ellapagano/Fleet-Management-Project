import java.io.Serializable;
import java.util.ArrayList;
//=================================================================================================
/**
 * The club's fleet: an arbitrary number of boats, with operations to add,
 * remove and find boats, and to report on them.
 *
 * @author Ella Pagano
 * @version 1.0
 */
public class Fleet implements Serializable {
//-------------------------------------------------------------------------------------------------
    /** Version identifier for serialization. */
    private static final long serialVersionUID = 1L;
//-------------------------------------------------------------------------------------------------
    /** The boats in the fleet, in the order they were added. */
    private final ArrayList<Boat> boats;
//-------------------------------------------------------------------------------------------------
    /**
     * Creates an empty fleet.
     */
    public Fleet() {

        boats = new ArrayList<Boat>();
    }
//-------------------------------------------------------------------------------------------------
    /**
     * Adds a boat to the end of the fleet.
     *
     * @param boat the boat to add
     */
    public void addBoat(Boat boat) {

        boats.add(boat);
    }
//-------------------------------------------------------------------------------------------------
    /**
     * Finds a boat by name, ignoring case.
     *
     * @param name the name to look for
     * @return the matching boat, or null if there is none
     */
    public Boat findBoat(String name) {

        Boat found;
        int index;

        found = null;
        index = 0;
//----Stop searching as soon as the boat is found
        while (found == null && index < boats.size()) {
            if (boats.get(index).getName().equalsIgnoreCase(name.trim())) {
                found = boats.get(index);
            }
            index++;
        }
        return(found);
    }
//-------------------------------------------------------------------------------------------------
    /**
     * Removes a boat by name, ignoring case.
     *
     * @param name the name of the boat to remove
     * @return true if a boat was removed, false if it was not found
     */
    public boolean removeBoat(String name) {

        Boat boat;

        boat = findBoat(name);
        if (boat == null) {
            return(false);
        } else {
            boats.remove(boat);
            return(true);
        }
    }
//-------------------------------------------------------------------------------------------------
    /**
     * Returns the total paid for all boats in the fleet.
     *
     * @return the sum of purchase prices
     */
    public double getTotalPaid() {

        double total;
        int index;

        total = 0.0;
        for (index = 0; index < boats.size(); index++) {
            total += boats.get(index).getPurchasePrice();
        }
        return(total);
    }
//-------------------------------------------------------------------------------------------------
    /**
     * Returns the total spent maintaining all boats in the fleet.
     *
     * @return the sum of expenses
     */
    public double getTotalSpent() {

        double total;
        int index;

        total = 0.0;
        for (index = 0; index < boats.size(); index++) {
            total += boats.get(index).getExpenses();
        }
        return(total);
    }
//-------------------------------------------------------------------------------------------------
    /**
     * Prints the fleet report: one line per boat followed by the totals.
     */
    public void printReport() {

        int index;

        System.out.println("Fleet report:");
        for (index = 0; index < boats.size(); index++) {
            System.out.println("    " + boats.get(index));
        }
//----The totals line is padded to line up with the boat lines
        System.out.printf("    %-49s : Paid $%9.2f : Spent $%9.2f\n","Total",getTotalPaid(),
                getTotalSpent());
    }
//-------------------------------------------------------------------------------------------------
}
//=================================================================================================

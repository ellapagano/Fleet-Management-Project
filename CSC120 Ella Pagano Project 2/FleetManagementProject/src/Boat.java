import java.io.Serializable;
//=================================================================================================
/**
 * A single boat owned by the club, together with the money spent maintaining it.
 * A boat enforces the Commodore's policy: the club may not spend more on a boat
 * than it cost to buy the boat.
 *
 * @author Ella Pagano
 * @version 1.0
 */
public class Boat implements Serializable {
//-------------------------------------------------------------------------------------------------
    /** Version identifier for serialization. */
    private static final long serialVersionUID = 1L;
    /** Cents in a dollar, for comparing money amounts exactly. */
    private static final int CENTS_PER_DOLLAR = 100;
//-------------------------------------------------------------------------------------------------
    /** Sailing or power. */
    private final BoatType type;
    /** The boat's name. */
    private final String name;
    /** Year of manufacture. */
    private final short year;
    /** Make/model, e.g. "Tartan". */
    private final String makeModel;
    /** Length in feet, up to 100'. */
    private final byte length;
    /** Purchase price in dollars, less than a million. */
    private final double purchasePrice;
    /** Total spent maintaining the boat so far, in dollars. */
    private double expenses;
//-------------------------------------------------------------------------------------------------
    /**
     * Creates a boat with no expenses recorded yet.
     *
     * @param newType          sailing or power
     * @param newName          the boat's name
     * @param newYear          year of manufacture
     * @param newMakeModel     make/model of the boat
     * @param newLength        length in feet
     * @param newPurchasePrice price paid for the boat
     */
    public Boat(BoatType newType,String newName,short newYear,String newMakeModel,
                byte newLength,double newPurchasePrice) {

        type = newType;
        name = newName;
        year = newYear;
        makeModel = newMakeModel;
        length = newLength;
        purchasePrice = newPurchasePrice;
        expenses = 0.0;
    }
//-------------------------------------------------------------------------------------------------
    /**
     * Returns the boat's name.
     *
     * @return the name
     */
    public String getName() {

        return(name);
    }
//-------------------------------------------------------------------------------------------------
    /**
     * Returns the price paid for the boat.
     *
     * @return the purchase price
     */
    public double getPurchasePrice() {

        return(purchasePrice);
    }
//-------------------------------------------------------------------------------------------------
    /**
     * Returns the total spent maintaining the boat.
     *
     * @return the expenses so far
     */
    public double getExpenses() {

        return(expenses);
    }
//-------------------------------------------------------------------------------------------------
    /**
     * Returns how much more may be spent on this boat under the Commodore's policy.
     *
     * @return purchase price minus expenses so far
     */
    public double getRemainingBudget() {

        return(purchasePrice - expenses);
    }
//-------------------------------------------------------------------------------------------------
    /**
     * Checks whether an expense is allowed. Amounts are compared in whole cents
     * so that an expense landing exactly on the purchase price is permitted
     * despite floating point rounding.
     *
     * @param amount the proposed expense
     * @return true if expenses plus amount do not exceed the purchase price
     */
    public boolean canSpend(double amount) {

//----Compare whole cents so floating point rounding cannot block an exact amount
        return(Math.round((expenses + amount) * CENTS_PER_DOLLAR) <=
                Math.round(purchasePrice * CENTS_PER_DOLLAR));
    }
//-------------------------------------------------------------------------------------------------
    /**
     * Records an expense if the Commodore's policy allows it.
     *
     * @param amount the proposed expense
     * @return true if the expense was authorized and recorded
     */
    public boolean spend(double amount) {

        if (canSpend(amount)) {
            expenses += amount;
            return(true);
        } else {
            return(false);
        }
    }
//-------------------------------------------------------------------------------------------------
    /**
     * Formats the boat as one line of the fleet report.
     *
     * @return the formatted report line
     */
    @Override
    public String toString() {

        return(String.format("%-7s %-20s %4d %-10s %3d' : Paid $%9.2f : Spent $%9.2f",
                type,name,year,makeModel,length,purchasePrice,expenses));
    }
//-------------------------------------------------------------------------------------------------
}
//=========================================================================================
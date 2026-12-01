/** Plain data about a customer, handed from the controller to the boundary classes (no logic). */
public class CustomerInfo {

    private final String customerId;
    private final String fullName;
    private final String address;
    private final String phoneNumber;
    private final boolean employed;
    private final int accountCount;

    public CustomerInfo(String customerId, String fullName, String address, String phoneNumber,
                        boolean employed, int accountCount) {
        this.customerId = customerId;
        this.fullName = fullName;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.employed = employed;
        this.accountCount = accountCount;
    }

    public String getCustomerId()  { return customerId; }
    public String getFullName()    { return fullName; }
    public String getAddress()     { return address; }
    public String getPhoneNumber() { return phoneNumber; }
    public boolean isEmployed()    { return employed; }
    public int getAccountCount()   { return accountCount; }
}

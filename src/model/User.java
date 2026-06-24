package src.model;

public class User {
    private int    id;
    private String role;           // "customer" or "seller"
    private String username;
    private String password;
    private String firstName;
    private String middleName;
    private String lastName;
    private String birthdate;
    private String locationAddress;
    private String contactNumber;

    public User() {}

    public User(int id, String role, String username, String password,
                String firstName, String middleName, String lastName,
                String birthdate, String locationAddress, String contactNumber) {
        this.id              = id;
        this.role            = role;
        this.username        = username;
        this.password        = password;
        this.firstName       = firstName;
        this.middleName      = middleName;
        this.lastName        = lastName;
        this.birthdate       = birthdate;
        this.locationAddress = locationAddress;
        this.contactNumber   = contactNumber;
    }

    public int    getId()              { return id; }
    public String getRole()            { return role; }
    public String getUsername()        { return username; }
    public String getPassword()        { return password; }
    public String getFirstName()       { return firstName; }
    public String getMiddleName()      { return middleName; }
    public String getLastName()        { return lastName; }
    public String getBirthdate()       { return birthdate; }
    public String getLocationAddress() { return locationAddress; }
    public String getContactNumber()   { return contactNumber; }

    public void setId(int id)                        { this.id = id; }
    public void setRole(String role)                 { this.role = role; }
    public void setUsername(String username)         { this.username = username; }
    public void setPassword(String password)         { this.password = password; }
    public void setFirstName(String firstName)       { this.firstName = firstName; }
    public void setMiddleName(String middleName)     { this.middleName = middleName; }
    public void setLastName(String lastName)         { this.lastName = lastName; }
    public void setBirthdate(String birthdate)       { this.birthdate = birthdate; }
    public void setLocationAddress(String a)         { this.locationAddress = a; }
    public void setContactNumber(String c)           { this.contactNumber = c; }
}
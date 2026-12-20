/**
 * Abstract parent class for shared user fields across patients and practitioners.
 */
public abstract class User {
    private final String id;
    private final String name;
    private String contactDetails;

    public User(String id, String name, String contactDetails) {
        if (id == null || id.isBlank()) {
            throw new OCLConstraintViolationException("User id must not be null or empty.");
        }
        if (name == null || name.isBlank()) {
            throw new OCLConstraintViolationException("User name must not be null or empty.");
        }
        this.id = id;
        this.name = name;
        this.contactDetails = contactDetails;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getContactDetails() { return contactDetails; }
    public void setContactDetails(String contactDetails) { this.contactDetails = contactDetails; }

    public abstract String getRole();
}

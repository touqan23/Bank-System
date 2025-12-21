package Classes;

public class Admin extends User {
    public Admin(String idNumber, String name) {
        super(idNumber, name, Role.ADMIN);
    }
}

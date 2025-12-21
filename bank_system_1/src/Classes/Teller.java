package Classes;

public class Teller extends User {
    public Teller(String idNumber, String name) {
        super(idNumber, name, Role.TELLER);
    }
}

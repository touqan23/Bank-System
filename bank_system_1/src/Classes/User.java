 /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Classes;

/**
 *
 * @author Touqa2003
 */
public class User {
     private String phoneNumber;
    private String name;
    private Role role;

    public User(String idNumber, String name, Role role) {
        this.phoneNumber = idNumber;
        this.name = name;
        this.role = role;
    }

    // Getters
    public String getIdNumber() {
        return phoneNumber;
    }

    public String getName() {
        return name;
    }

    public Role getRole() {
        return role;
    }

    // Setters
    public void setIdNumber(String idNumber) {
        this.phoneNumber = idNumber;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setRole(Role role) {
        this.role = role;
    }

  
    // Display Info
    public void displayInfo() {
        System.out.println("Customer Info:");
        System.out.println("Name: " + name);
        System.out.println("ID Number: " + phoneNumber);
        System.out.println("Role: " + role);
    }
}

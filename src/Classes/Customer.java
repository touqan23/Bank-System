/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Classes;

/**
 *
 * @author Touqa2003
 */
public class Customer extends User {

    public Customer(String idNumber, String name) {
        super(idNumber, name, Role.CUSTOMER);
    }
}


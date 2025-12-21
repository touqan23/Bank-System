import Account.State.AccountState;
import Account.Type.SavingAccount;
import Classes.Customer;
import Classes.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SavingAccount class
 */
@ExtendWith(MockitoExtension.class)
class SavingAccountTest {

    @Mock
    private Customer mockCustomer;

    private SavingAccount savingAccount;

    /**
     * @BeforeEach runs before each test method
     * Use lenient() for mock setups that might not be used in every test
     */
    @BeforeEach
    void setUp() {
        // Use lenient() to avoid UnnecessaryStubbingException
        lenient().when(mockCustomer.getName()).thenReturn("Test User");
        lenient().when(mockCustomer.getIdNumber()).thenReturn("12345");
        lenient().when(mockCustomer.getRole()).thenReturn(Role.CUSTOMER);

        savingAccount = new SavingAccount("ACC001", mockCustomer, 1000.0);
    }

    @Test
    void testDeposit_ShouldIncreaseBalance() {
        double initialBalance = savingAccount.getBalance();
        double depositAmount = 500.0;

        double newBalance = savingAccount.deposite(depositAmount);

        assertEquals(1500.0, newBalance, 0.001, "Balance should be 1500 after deposit");
        assertEquals(1500.0, savingAccount.getBalance(), 0.001);
        assertEquals(initialBalance + depositAmount, newBalance, 0.001);
    }

    @Test
    void testDeposit_WithNegativeAmount_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            savingAccount.deposite(-100.0);
        }, "Should throw exception for negative deposit");

        assertEquals(1000.0, savingAccount.getBalance(), 0.001);
    }

    @Test
    void testDeposit_WithZeroAmount_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            savingAccount.deposite(0.0);
        }, "Should throw exception for zero deposit");
    }

    @Test
    void testWithdraw_ShouldDecreaseBalance() {
        double withdrawalAmount = 300.0;

        double newBalance = savingAccount.withdraw(withdrawalAmount);

        assertEquals(700.0, newBalance, 0.001, "Balance should be 700 after withdrawal");
        assertEquals(700.0, savingAccount.getBalance(), 0.001);
    }

    @Test
    void testWithdraw_WithInsufficientBalance_ShouldStillProcess() {
        // Your code allows negative balance
        double withdrawalAmount = 1500.0;

        double newBalance = savingAccount.withdraw(withdrawalAmount);

        assertEquals(-500.0, newBalance, 0.001, "Balance can go negative");
    }

    @Test
    void testMultipleDeposits_ShouldAccumulate() {
        savingAccount.deposite(100.0);
        savingAccount.deposite(200.0);
        savingAccount.deposite(300.0);

        assertEquals(1600.0, savingAccount.getBalance(), 0.001);
    }

    @Test
    void testDepositAndWithdrawal_ShouldUpdateBalanceCorrectly() {
        savingAccount.deposite(500.0);  // Balance: 1500
        savingAccount.withdraw(300.0);   // Balance: 1200
        savingAccount.deposite(200.0);   // Balance: 1400

        assertEquals(1400.0, savingAccount.getBalance(), 0.001);
    }

    @Test
    void testGetAccountNumber_ShouldReturnCorrectNumber() {
        assertEquals("ACC001", savingAccount.getAccountNumber());
    }

    @Test
    void testGetOwner_ShouldReturnMockedCustomer() {
        Customer owner = (Customer) savingAccount.getOwner();

        assertNotNull(owner, "Owner should not be null");
        assertEquals("Test User", owner.getName());

        verify(mockCustomer, times(1)).getName();
    }

    @Test
    void testInitialState_ShouldBeActive() {
        AccountState state = savingAccount.getState();

        assertNotNull(state);
        assertEquals("Active", state.getStateName());
    }

    @Test
    void testGetAccountType_ShouldReturnSavingAccount() {
        assertEquals("SavingAccount", savingAccount.getAccountType());
    }

    @Test
    void testIsComposite_ShouldReturnFalse() {
        assertFalse(savingAccount.isComposite(), "Saving account should not be composite");
    }

    /**
     * FIXED: Transfer test with correct expected values
     */
    @Test
    void testTransferMoney_ShouldTransferToDestination() {
        // Create destination account
        Customer mockDestCustomer = mock(Customer.class);
        lenient().when(mockDestCustomer.getName()).thenReturn("Destination User");

        SavingAccount destinationAccount = new SavingAccount("ACC002", mockDestCustomer, 500.0);

        // Initial balances: source=1000, destination=500
        // After transfer of 200: source=800, destination=700

        savingAccount.transferMoney(destinationAccount, 200.0);

        // Source account decreased by 200
        assertEquals(800.0, savingAccount.getBalance(), 0.001,
                "Source account should have 800 after transferring 200");

        // Destination account increased by 200
        assertEquals(700.0, destinationAccount.getBalance(), 0.001,
                "Destination account should have 700 after receiving 200");
    }

    @Test
    void testLargeDeposit_ShouldWork() {
        double largeAmount = 1000000.0;

        savingAccount.deposite(largeAmount);

        assertEquals(1001000.0, savingAccount.getBalance(), 0.001);
    }

    @Test
    void testDecimalAmounts_ShouldHandlePrecision() {
        savingAccount.deposite(123.45);
        savingAccount.withdraw(23.45);

        assertEquals(1100.0, savingAccount.getBalance(), 0.001);
    }
}
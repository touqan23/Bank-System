import Account.Type.SavingAccount;
import Classes.Customer;
import Customer.Support.Observer.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Optimized Unit Tests for Observer Pattern
 * Demonstrates proper use of Mocks, Spies, and Verify
 */
@ExtendWith(MockitoExtension.class)
class ObserverPatternTest {

    private ByteArrayOutputStream outputStream;
    private PrintStream originalOut;

    @BeforeEach
    void setUp() {
        // Capture console output to verify notifications
        outputStream = new ByteArrayOutputStream();
        originalOut = System.out;
        System.setOut(new PrintStream(outputStream));
    }

    @AfterEach
    void tearDown() {
        // Restore original output stream
        System.setOut(originalOut);
    }

    /**
     * Test 1: Account should have observers registered
     */
    @Test
    void testAccount_ShouldHaveObserversRegistered() {
        Customer customer = new Customer("12345", "Test User");
        SavingAccount account = new SavingAccount("OBS001", customer, 1000.0);

        assertNotNull(account.observers);
        assertEquals(3, account.observers.size(),
            "Should have 3 observers: Email, SMS, Notification");
    }

    /**
     * Test 2: Deposit should notify all observers
     */
    @Test
    void testDeposit_ShouldNotifyObservers() {
        Customer customer = new Customer("12345", "Observer Test User");
        SavingAccount account = new SavingAccount("OBS001", customer, 1000.0);

        outputStream.reset();

        // Act
        account.deposite(500.0);

        // Assert
        String output = outputStream.toString();

        assertTrue(output.contains("Email: ") && output.contains("Your Balance is: 1500"),
            "Should notify via Email");
        assertTrue(output.contains("Sms: ") && output.contains("Your Balance is: 1500"),
            "Should notify via SMS");
        assertTrue(output.contains("Notification: ") && output.contains("Your Balance is: 1500"),
            "Should notify via Notification");
    }

    /**
     * Test 3: Withdrawal should notify all observers
     */
    @Test
    void testWithdrawal_ShouldNotifyObservers() {
        Customer customer = new Customer("12345", "Test User");
        SavingAccount account = new SavingAccount("OBS001", customer, 1000.0);

        outputStream.reset();

        account.withdraw(300.0);

        String output = outputStream.toString();
        assertTrue(output.contains("Your Balance is: 700"),
            "Should notify with new balance");
    }

    /**
     * Test 4: Multiple operations should trigger multiple notifications
     */
    @Test
    void testMultipleOperations_ShouldTriggerMultipleNotifications() {
        Customer customer = new Customer("12345", "Test User");
        SavingAccount account = new SavingAccount("OBS001", customer, 1000.0);

        outputStream.reset();

        account.deposite(200.0);  // Balance: 1200
        account.withdraw(100.0);   // Balance: 1100
        account.deposite(300.0);   // Balance: 1400

        String output = outputStream.toString();

        assertTrue(output.contains("1200"), "Should show balance 1200");
        assertTrue(output.contains("1100"), "Should show balance 1100");
        assertTrue(output.contains("1400"), "Should show balance 1400");
    }

    /**
     * Test 5: Observer can be added dynamically
     */
    @Test
    void testAddObserver_Dynamically() {
        Customer customer = new Customer("12345", "Test User");
        SavingAccount account = new SavingAccount("OBS001", customer, 1000.0);

        // Create a custom observer
        AccountObserver customObserver = new AccountObserver() {
            @Override
            public void update(double amount) {
                System.out.println("Custom Observer: Balance = " + amount);
            }
        };

        outputStream.reset();

        account.subscribe(customObserver);
        account.deposite(100.0);

        String output = outputStream.toString();
        assertTrue(output.contains("Custom Observer: Balance = 1100"),
            "Custom observer should receive notifications");
    }

    /**
     * Test 6: Account name is accessible through subject interface
     */
    @Test
    void testGetAccountName_ShouldReturnOwnerName() {
        Customer customer = new Customer("12345", "Observer Test User");
        SavingAccount account = new SavingAccount("OBS001", customer, 1000.0);

        assertEquals("Observer Test User", account.getAccountName());
    }

    /**
     * Test 7: UpdateAll is called on deposit - Using SPY
     * This demonstrates how to verify method calls on real objects
     */
    @Test
    void testUpdateAll_CalledOnDeposit_UsingSpy() {
        Customer customer = new Customer("12345", "Spy Test");
        SavingAccount realAccount = new SavingAccount("SPY001", customer, 1000.0);

        // Create a spy - wraps real object, allows verification
        SavingAccount spyAccount = spy(realAccount);

        outputStream.reset();

        // Act
        spyAccount.deposite(100.0);

        // Assert - verify the method was called
        verify(spyAccount, times(1)).updateAll();
    }

    /**
     * Test 8: UpdateAll is called on withdrawal - Using SPY
     */
    @Test
    void testUpdateAll_CalledOnWithdraw_UsingSpy() {
        Customer customer = new Customer("12345", "Spy Test");
        SavingAccount realAccount = new SavingAccount("SPY002", customer, 1000.0);

        SavingAccount spyAccount = spy(realAccount);

        outputStream.reset();

        spyAccount.withdraw(200.0);

        verify(spyAccount, times(1)).updateAll();
    }

    /**
     * Test 9: Email observer updates correctly - Using MOCK
     * This demonstrates mocking a dependency (AccountSubject)
     */
    @Test
    void testEmailObserver_Update_UsingMock() {
        outputStream.reset();

        // Mock the subject that Email observer depends on
        AccountSubject mockSubject = mock(AccountSubject.class);
        when(mockSubject.getAccountName()).thenReturn("Test Account");

        Email emailObserver = new Email(mockSubject);

        // Act
        emailObserver.update(2500.0);

        // Assert
        String output = outputStream.toString();
        assertTrue(output.contains("[Test Account] Email: Your Balance is: 2500"),
            "Email observer should format message correctly");

        // Verify the mock was called
        verify(mockSubject, times(1)).subscribe(emailObserver);
        verify(mockSubject, times(1)).getAccountName();
    }

    /**
     * Test 10: SMS observer updates correctly - Using MOCK
     */
    @Test
    void testSmsObserver_Update_UsingMock() {
        outputStream.reset();

        AccountSubject mockSubject = mock(AccountSubject.class);
        when(mockSubject.getAccountName()).thenReturn("Test Account");

        Sms smsObserver = new Sms(mockSubject);

        smsObserver.update(1800.0);

        String output = outputStream.toString();
        assertTrue(output.contains("[Test Account] Sms: Your Balance is: 1800"),
            "SMS observer should format message correctly");

        verify(mockSubject, times(1)).subscribe(smsObserver);
        verify(mockSubject, times(1)).getAccountName();
    }

    /**
     * Test 11: Notification observer updates correctly - Using MOCK
     */
    @Test
    void testNotificationObserver_Update_UsingMock() {
        outputStream.reset();

        AccountSubject mockSubject = mock(AccountSubject.class);
        when(mockSubject.getAccountName()).thenReturn("Test Account");

        Notification notificationObserver = new Notification(mockSubject);

        notificationObserver.update(3200.0);

        String output = outputStream.toString();
        assertTrue(output.contains("[Test Account] Notification: Your Balance is: 3200"),
            "Notification observer should format message correctly");

        verify(mockSubject, times(1)).subscribe(notificationObserver);
        verify(mockSubject, times(1)).getAccountName();
    }

    /**
     * Test 12: Multiple accounts have separate observers
     */
    @Test
    void testMultipleAccounts_SeparateObservers() {
        Customer customer1 = new Customer("11111", "First User");
        Customer customer2 = new Customer("22222", "Second User");

        SavingAccount account1 = new SavingAccount("ACC001", customer1, 1000.0);
        SavingAccount account2 = new SavingAccount("ACC002", customer2, 2000.0);

        assertNotNull(account1.observers);
        assertNotNull(account2.observers);
        assertEquals(3, account1.observers.size());
        assertEquals(3, account2.observers.size());

        // Observers should be different instances
        assertNotEquals(account1.observers, account2.observers);
    }

    /**
     * Test 13: Observer receives correct balance after multiple operations
     */
    @Test
    void testObserver_TracksBalanceAccurately() {
        Customer customer = new Customer("12345", "Test User");
        SavingAccount account = new SavingAccount("OBS001", customer, 1000.0);

        outputStream.reset();

        account.deposite(500.0);   // 1500
        account.withdraw(200.0);   // 1300
        account.deposite(100.0);   // 1400
        account.withdraw(400.0);   // 1000

        String output = outputStream.toString();

        assertTrue(output.contains("1000.0") || output.contains("1000"),
            "Final balance should be notified");
    }

}
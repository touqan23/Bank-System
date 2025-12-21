import Account.Type.CheckingAccount;
import Classes.Customer;
import Customer.Support.Observer.AccountObserver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for CheckingAccount
 * Combines state-based testing (JUnit)
 * and interaction-based testing (Mockito)
 */
@ExtendWith(MockitoExtension.class)
class CheckingAccountTest {

    private CheckingAccount checkingAccount;
    private Customer customer;
    private final double OVERDRAFT_LIMIT = 500.0;

    @BeforeEach //التابع هاد سينفذ قبل كل اختبار
    void setUp() {
        customer = new Customer("54321", "Checking User");
        checkingAccount = new CheckingAccount("CHK001", customer, 1000.0, OVERDRAFT_LIMIT);
    }

    // -------------------------------
    // JUNIT STATE-BASED TESTS
    // -------------------------------

    @Test
    //يتحقق من أن الإيداع يزيد الرصيد
    void deposit_shouldIncreaseBalance() {
        double result = checkingAccount.deposite(500.0);

        assertEquals(1500.0, result, 0.001);
        assertEquals(1500.0, checkingAccount.getBalance(), 0.001);
    }

    @Test
    //يتحقق من أن محاولة الإيداع بمبلغ سلبي يجب أن تثير استثناء
    void deposit_negativeAmount_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
                checkingAccount.deposite(-50.0)
        );
    }

    @Test
    //يتحقق من أن السحب ضمن الرصيد المتاح يعمل بنجاح
    void withdraw_withinBalance_shouldSucceed() {
        double result = checkingAccount.withdraw(300.0);
        assertEquals(700.0, result, 0.001);
    }

    @Test

    void withdraw_usingOverdraft_shouldAllowNegativeBalance() {
        double result = checkingAccount.withdraw(1200.0);
        assertEquals(-200.0, result, 0.001);
    }

    @Test
    void withdraw_exceedingOverdraftLimit_stillProcesses() {
        double result = checkingAccount.withdraw(1600.0);
        assertEquals(-600.0, result, 0.001);
    }

    // -------------------------------
    // MOCKITO INTERACTION TESTS
    // -------------------------------

    /**
     * Observer Pattern Test
     * Verifies that observers are notified on withdrawal
     */
    @Test
    void withdraw_shouldNotifyObservers() {
        AccountObserver observer = mock(AccountObserver.class);
        checkingAccount.subscribe(observer);

        checkingAccount.withdraw(100);

        verify(observer).update(anyDouble());
    }

    /**
     * Observer Pattern Test
     * Verifies notification on deposit
     */
    @Test
    void deposit_shouldNotifyObservers() {
        AccountObserver observer = mock(AccountObserver.class);
        checkingAccount.subscribe(observer);

        checkingAccount.deposite(200);

        verify(observer).update(anyDouble());
    }

    /**
     * Mockito Spy Test
     * Verifies internal behavior during transfer
     */
    @Test
    void transferMoney_shouldWithdrawAndDeposit() {
        CheckingAccount sourceSpy = spy(checkingAccount);

        CheckingAccount destination = mock(CheckingAccount.class);

        sourceSpy.transferMoney(destination, 300);

        verify(sourceSpy).withdraw(300);
        verify(destination).deposite(300);
    }

    /**
     * Boundary condition using spy
     */
    @Test
    void overdraftBoundary_shouldBeAllowed() {
        CheckingAccount spyAccount = spy(
                new CheckingAccount("CHK002", customer, 1000, 500)
        );

        spyAccount.withdraw(1500);

        verify(spyAccount).withdraw(1500);
        assertEquals(-500.0, spyAccount.getBalance(), 0.001);
    }
}
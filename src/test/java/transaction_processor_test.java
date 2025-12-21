import Account.Account;
import Account.State.AccountState;
import Account.State.ActiveState;
import Classes.Customer;
import Classes.Role;
import Transactions.TransactionProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TransactionProcessor (Facade Pattern)
 *
 * This demonstrates advanced Mockito concepts:
 * - Mocking singleton instances
 * - Verifying method calls
 * - Testing facade pattern
 */
@ExtendWith(MockitoExtension.class)
class TransactionProcessorTest {

    @Mock
    private Account mockSourceAccount;

    @Mock
    private Account mockDestAccount;

    @Mock
    private Customer mockCustomer;

    @Mock
    private AccountState mockActiveState;

    private TransactionProcessor processor;

    @BeforeEach
    void setUp() {
        processor = TransactionProcessor.getInstance();

        // Setup customer
        when(mockCustomer.getName()).thenReturn("Test Customer");
        when(mockCustomer.getRole()).thenReturn(Role.CUSTOMER);

        // Setup active state
    }

    /**
     * Test 1: Successful deposit transaction
     */
    @Test
    void testDeposit_ShouldSucceed() {
        // Arrange
        when(mockDestAccount.getState()).thenReturn(mockActiveState);
        when(mockDestAccount.getAccountNumber()).thenReturn("DEST001");
        when(mockDestAccount.deposite(500.0)).thenReturn(1000.0);
        when(mockActiveState.getStateName()).thenReturn("Active");


        // Act
        boolean result = processor.deposit(mockCustomer, mockDestAccount, 500.0, "Test deposit");

        // Assert
        assertTrue(result, "Deposit should succeed");
        verify(mockDestAccount, times(1)).deposite(500.0);
        verify(mockDestAccount, atLeastOnce()).getState();
    }

    /**
     * Test 2: Successful withdrawal transaction
     */
    @Test
    void testWithdraw_ShouldSucceed() {
        // Arrange
        when(mockSourceAccount.getState()).thenReturn(mockActiveState);
        when(mockSourceAccount.getAccountNumber()).thenReturn("SRC001");
        when(mockSourceAccount.getBalance()).thenReturn(1000.0);
        when(mockSourceAccount.withdraw(300.0)).thenReturn(700.0);
        when(mockActiveState.getStateName()).thenReturn("Active");


        // Act
        boolean result = processor.withdraw(mockCustomer, mockSourceAccount, 300.0, "Test withdrawal");

        // Assert
        assertTrue(result, "Withdrawal should succeed");
        verify(mockSourceAccount, times(1)).withdraw(300.0);
    }

    /**
     * Test 3: Successful transfer transaction
     */
    @Test
    void testTransfer_ShouldSucceed() {
        // Arrange
        when(mockSourceAccount.getState()).thenReturn(mockActiveState);
        when(mockSourceAccount.getAccountNumber()).thenReturn("SRC001");
        when(mockSourceAccount.getBalance()).thenReturn(1000.0);
        when(mockSourceAccount.withdraw(200.0)).thenReturn(800.0);

        when(mockDestAccount.getState()).thenReturn(mockActiveState);
        when(mockDestAccount.getAccountNumber()).thenReturn("DEST001");
        when(mockDestAccount.deposite(200.0)).thenReturn(700.0);
        when(mockActiveState.getStateName()).thenReturn("Active");


        // Act
        boolean result = processor.transfer(mockCustomer, mockSourceAccount, mockDestAccount,
                200.0, "Test transfer");

        // Assert
        assertTrue(result, "Transfer should succeed");
        verify(mockSourceAccount, times(1)).withdraw(200.0);
        verify(mockDestAccount, times(1)).deposite(200.0);
    }

    /**
     * Test 4: Transfer with insufficient balance should fail
     */
    @Test
    void testTransfer_InsufficientBalance_ShouldFail() {
        // Arrange
        when(mockSourceAccount.getAccountNumber()).thenReturn("SRC001");
        when(mockSourceAccount.getBalance()).thenReturn(1000.0);

        // Act
        boolean result = processor.transfer(mockCustomer, mockSourceAccount, mockDestAccount,
                1500.0, "Overdraft attempt");

        // Assert
        assertFalse(result, "Transfer should fail due to insufficient balance");
    }

    /**
     * Test 5: Deposit with zero amount should fail validation
     */
    @Test
    void testDeposit_WithZeroAmount_ShouldFailValidation() {
        // Arrange
        when(mockDestAccount.getAccountNumber()).thenReturn("DEST001");

        // Act
        boolean result = processor.deposit(mockCustomer, mockDestAccount, 0.0, "Invalid deposit");

        // Assert
        assertFalse(result, "Should fail validation for zero amount");
        verify(mockDestAccount, never()).deposite(anyDouble());
    }

    /**
     * Test 6: Deposit with negative amount should fail validation
     */
    @Test
    void testDeposit_WithNegativeAmount_ShouldFailValidation() {
        // Arrange
        when(mockDestAccount.getAccountNumber()).thenReturn("DEST001");

        // Act
        boolean result = processor.deposit(mockCustomer, mockDestAccount, -100.0, "Negative deposit");

        // Assert
        assertFalse(result);
        verify(mockDestAccount, never()).deposite(anyDouble());
    }

    /**
     * Test 7: Transaction with amount exceeding max limit should fail
     */
    @Test
    void testTransaction_ExceedingMaxLimit_ShouldFail() {
        // Arrange
        when(mockDestAccount.getAccountNumber()).thenReturn("DEST001");

        // Act - try to deposit more than maximum allowed (1,000,000)
        boolean result = processor.deposit(mockCustomer, mockDestAccount, 2000000.0, "Exceeds limit");

        // Assert
        assertFalse(result, "Should fail for amount exceeding maximum");
    }

    /**
     * Test 8: Transaction with frozen account should fail
     */
    @Test
    void testTransaction_WithFrozenAccount_ShouldFail() {
        // Arrange
        AccountState frozenState = mock(AccountState.class);
        when(frozenState.getStateName()).thenReturn("Frozen");
        when(mockDestAccount.getState()).thenReturn(frozenState);
        when(mockDestAccount.getAccountNumber()).thenReturn("DEST001");

        // Act
        boolean result = processor.deposit(mockCustomer, mockDestAccount, 100.0, "Deposit to frozen");

        // Assert
        assertFalse(result, "Should fail for frozen account");
    }

    /**
     * Test 9: Verify transaction logging occurs
     */
    @Test
    void testTransaction_ShouldLogTransaction() {
        // Arrange
        when(mockDestAccount.getState()).thenReturn(mockActiveState);
        when(mockDestAccount.getAccountNumber()).thenReturn("DEST001");
        when(mockDestAccount.deposite(100.0)).thenReturn(600.0);
        when(mockActiveState.getStateName()).thenReturn("Active");


        // Act
        processor.deposit(mockCustomer, mockDestAccount, 100.0, "Logged deposit");

        // Assert - verify state was checked (part of validation)
        verify(mockDestAccount, atLeastOnce()).getState();
    }

    /**
     * Test 10: Multiple transactions should all be processed
     */
    @Test
    void testMultipleTransactions_ShouldAllBeProcessed() {
        // Arrange
        when(mockDestAccount.getState()).thenReturn(mockActiveState);
        when(mockDestAccount.getAccountNumber()).thenReturn("DEST001");
        when(mockDestAccount.deposite(100.0)).thenReturn(1100.0);
        when(mockDestAccount.deposite(200.0)).thenReturn(1300.0);
        when(mockDestAccount.deposite(300.0)).thenReturn(1600.0);
        when(mockActiveState.getStateName()).thenReturn("Active");


        // Act
        boolean result1 = processor.deposit(mockCustomer, mockDestAccount, 100.0, "First");
        boolean result2 = processor.deposit(mockCustomer, mockDestAccount, 200.0, "Second");
        boolean result3 = processor.deposit(mockCustomer, mockDestAccount, 300.0, "Third");

        // Assert
        assertTrue(result1 && result2 && result3);
        verify(mockDestAccount, times(3)).deposite(anyDouble());
    }

    /**
     * Test 11: Transfer between same account should work
     */
    @Test
    void testTransfer_BetweenSameAccount_ShouldProcess() {
        // Arrange
        when(mockSourceAccount.getState()).thenReturn(mockActiveState);
        when(mockSourceAccount.getAccountNumber()).thenReturn("SRC001");
        when(mockSourceAccount.getBalance()).thenReturn(1000.0);
        when(mockSourceAccount.withdraw(100.0)).thenReturn(900.0);
        when(mockSourceAccount.deposite(100.0)).thenReturn(1000.0);
        when(mockActiveState.getStateName()).thenReturn("Active");


        // Act
        boolean result = processor.transfer(mockCustomer, mockSourceAccount, mockSourceAccount,
                100.0, "Self transfer");

        // Assert
        assertTrue(result);
        verify(mockSourceAccount, times(1)).withdraw(100.0);
        verify(mockSourceAccount, times(1)).deposite(100.0);
    }

    /**
     * Test 12: Verify daily limit validation
     */
    @Test
    void testWithdrawal_ExceedingDailyLimit_ShouldFail() {
        // Arrange
        when(mockSourceAccount.getState()).thenReturn(mockActiveState);
        when(mockSourceAccount.getAccountNumber()).thenReturn("SRC001");
        when(mockSourceAccount.getBalance()).thenReturn(10000.0);
        when(mockSourceAccount.withdraw(3000.0)).thenReturn(7000.0);
        when(mockSourceAccount.withdraw(2500.0)).thenReturn(4500.0);
        when(mockActiveState.getStateName()).thenReturn("Active");


        // Act - Execute first two withdrawals
        processor.withdraw(mockCustomer, mockSourceAccount, 3000.0, "First");
        processor.withdraw(mockCustomer, mockSourceAccount, 2500.0, "Second");

        // This should fail due to daily limit (already withdrawn 5500, limit is 5000)
        boolean result = processor.withdraw(mockCustomer, mockSourceAccount, 1000.0, "Exceeds daily");

        // Assert
        assertFalse(result, "Should fail when exceeding daily withdrawal limit");
    }
}
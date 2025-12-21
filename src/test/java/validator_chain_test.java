import Account.Account;
import Account.State.AccountState;
import Account.Type.CheckingAccount;
import Classes.Customer;
import Transactions.Transaction;
import Transactions.TransactionProcessor;
import Transactions.TransactionType;
import Transactions.Validattion.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * OPTIMIZED Unit Tests for Chain of Responsibility Pattern
 * 
 * KEY CHANGES:
 * - Removed unnecessary stubbing from @BeforeEach
 * - Configure mocks per-test only when needed
 * - No UnnecessaryStubbingException errors
 */
@ExtendWith(MockitoExtension.class)
class ValidatorChainTest {

    @Mock
    private Account mockSourceAccount;

    @Mock
    private Account mockDestAccount;

    private TransactionValidator validatorChain;
    private AccountState mockActiveState;

    @BeforeEach
    void setUp() {
        // Create validators
        AmountValidator amountValidator = new AmountValidator();
        BalanceValidator balanceValidator = new BalanceValidator();
        AccountStateValidator stateValidator = new AccountStateValidator();
        DailyLimitValidator limitValidator = new DailyLimitValidator();

        // Link the chain
        amountValidator.setNext(balanceValidator);
        balanceValidator.setNext(stateValidator);
        stateValidator.setNext(limitValidator);

        validatorChain = amountValidator;

        // Create active state (used in most tests)
        mockActiveState = mock(AccountState.class);
//        when(mockActiveState.getStateName()).thenReturn("Active");
    }

    // ========== AMOUNT VALIDATOR TESTS ==========

    /**
     * Test 1: Valid amount should pass
     * No mocks needed - amount validator doesn't check accounts
     */
    @Test
    void testAmountValidator_ValidAmount_ShouldPass() {
        when(mockDestAccount.getState()).thenReturn(mockActiveState);
        when(mockActiveState.getStateName()).thenReturn("Active");


        Transaction transaction = new Transaction(
                TransactionType.DEPOSIT,
                null,
                mockDestAccount,
                100.0,
                "Valid deposit"
        );

        boolean result = validatorChain.validate(transaction);

        assertTrue(result, "Valid amount should pass validation");
        verify(mockDestAccount, atLeastOnce()).getState();
    }

    /**
     * Test 2: Amount too small should fail
     * Chain stops early - no state check needed
     */
    @Test
    void testAmountValidator_TooSmall_ShouldFail() {
        Transaction transaction = new Transaction(
                TransactionType.DEPOSIT,
                null,
                mockDestAccount,
                0.001,
                "Too small"
        );

        boolean result = validatorChain.validate(transaction);

        assertFalse(result, "Amount below minimum should fail");
        assertTrue(transaction.getFailureReason().contains("too small"));

        // Verify chain stopped early - state never checked
        verify(mockDestAccount, never()).getState();
    }

    /**
     * Test 3: Amount too large should fail
     */
    @Test
    void testAmountValidator_TooLarge_ShouldFail() {
        Transaction transaction = new Transaction(
                TransactionType.DEPOSIT,
                null,
                mockDestAccount,
                2000000.0,
                "Too large"
        );

        boolean result = validatorChain.validate(transaction);

        assertFalse(result);
        assertTrue(transaction.getFailureReason().contains("exceeds limit"));
        verify(mockDestAccount, never()).getState();
    }

    /**
     * Test 4: Boundary amount (minimum) should pass
     */
    @Test
    void testAmountValidator_MinimumBoundary_ShouldPass() {
        when(mockDestAccount.getState()).thenReturn(mockActiveState);
        when(mockActiveState.getStateName()).thenReturn("Active");


        Transaction transaction = new Transaction(
                TransactionType.DEPOSIT,
                null,
                mockDestAccount,
                0.01,
                "Minimum amount"
        );

        boolean result = validatorChain.validate(transaction);
        assertTrue(result);
    }

    /**
     * Test 5: Boundary amount (maximum) should pass
     */
    @Test
    void testAmountValidator_MaximumBoundary_ShouldPass() {
        when(mockDestAccount.getState()).thenReturn(mockActiveState);
        when(mockActiveState.getStateName()).thenReturn("Active");


        Transaction transaction = new Transaction(
                TransactionType.DEPOSIT,
                null,
                mockDestAccount,
                1000000.0,
                "Maximum amount"
        );

        boolean result = validatorChain.validate(transaction);
        assertTrue(result);
    }

    // ========== BALANCE VALIDATOR TESTS ==========

    /**
     * Test 6: Sufficient balance should pass
     */
    @Test
    void testBalanceValidator_SufficientBalance_ShouldPass() {
        // Setup mocks for this specific test
        when(mockSourceAccount.getBalance()).thenReturn(1000.0);
        when(mockSourceAccount.getState()).thenReturn(mockActiveState);
        when(mockSourceAccount.getAccountNumber()).thenReturn("SRC001");
        when(mockActiveState.getStateName()).thenReturn("Active");


        Transaction transaction = new Transaction(
                TransactionType.WITHDRAWAL,
                mockSourceAccount,
                null,
                500.0,
                "Valid withdrawal"
        );

        boolean result = validatorChain.validate(transaction);

        assertTrue(result);
        verify(mockSourceAccount, atLeastOnce()).getBalance();
        verify(mockSourceAccount, atLeastOnce()).getState();
    }

    /**
     * Test 7: Insufficient balance should fail
     */
    @Test
    void testBalanceValidator_InsufficientBalance_ShouldFail() {
        when(mockSourceAccount.getBalance()).thenReturn(1000.0);
//        when(mockSourceAccount.getAccountNumber()).thenReturn("SRC001");

        Transaction transaction = new Transaction(
                TransactionType.WITHDRAWAL,
                mockSourceAccount,
                null,
                1500.0,
                "Insufficient balance"
        );

        boolean result = validatorChain.validate(transaction);

        assertFalse(result);
        assertTrue(transaction.getFailureReason().contains("Insufficient balance"));
        verify(mockSourceAccount, atLeastOnce()).getBalance();
    }

    /**
     * Test 8: Deposit should skip balance check
     */
    @Test
    void testBalanceValidator_Deposit_ShouldSkip() {
        when(mockDestAccount.getState()).thenReturn(mockActiveState);
       // when(mockDestAccount.getAccountNumber()).thenReturn("DEST001");
        when(mockActiveState.getStateName()).thenReturn("Active");


        Transaction transaction = new Transaction(
                TransactionType.DEPOSIT,
                null,
                mockDestAccount,
                5000.0,
                "Large deposit"
        );

        boolean result = validatorChain.validate(transaction);

        assertTrue(result, "Deposits should skip balance validation");
        verify(mockDestAccount, atLeastOnce()).getState();
    }

    /**
     * Test 9: Exact balance withdrawal should pass
     */
    @Test
    void testBalanceValidator_ExactBalance_ShouldPass() {
        when(mockSourceAccount.getBalance()).thenReturn(1000.0);
        when(mockSourceAccount.getState()).thenReturn(mockActiveState);
        when(mockSourceAccount.getAccountNumber()).thenReturn("SRC001");
        when(mockActiveState.getStateName()).thenReturn("Active");


        Transaction transaction = new Transaction(
                TransactionType.WITHDRAWAL,
                mockSourceAccount,
                null,
                1000.0,
                "Withdraw all"
        );

        boolean result = validatorChain.validate(transaction);
        assertTrue(result);
    }

    // ========== ACCOUNT STATE VALIDATOR TESTS ==========

    /**
     * Test 10: Active accounts should pass
     */
    @Test
    void testStateValidator_ActiveAccount_ShouldPass() {
        when(mockSourceAccount.getBalance()).thenReturn(1000.0);
        when(mockSourceAccount.getState()).thenReturn(mockActiveState);
        when(mockSourceAccount.getAccountNumber()).thenReturn("SRC001");
        when(mockDestAccount.getState()).thenReturn(mockActiveState);
//        when(mockDestAccount.getAccountNumber()).thenReturn("DEST001");
        when(mockActiveState.getStateName()).thenReturn("Active");


        Transaction transaction = new Transaction(
                TransactionType.TRANSFER,
                mockSourceAccount,
                mockDestAccount,
                200.0,
                "Transfer between active accounts"
        );

        boolean result = validatorChain.validate(transaction);

        assertTrue(result);
        verify(mockSourceAccount, atLeastOnce()).getState();
        verify(mockDestAccount, atLeastOnce()).getState();
    }

    /**
     * Test 11: Frozen source account should fail
     */
    @Test
    void testStateValidator_FrozenSource_ShouldFail() {
        AccountState frozenState = mock(AccountState.class);
        when(frozenState.getStateName()).thenReturn("Frozen");

        when(mockSourceAccount.getBalance()).thenReturn(1000.0);
        when(mockSourceAccount.getState()).thenReturn(frozenState);
//        when(mockSourceAccount.getAccountNumber()).thenReturn("SRC001");

        Transaction transaction = new Transaction(
                TransactionType.WITHDRAWAL,
                mockSourceAccount,
                null,
                100.0,
                "Withdraw from frozen"
        );

        boolean result = validatorChain.validate(transaction);

        assertFalse(result);
        assertTrue(transaction.getFailureReason().contains("not active"));
        verify(mockSourceAccount, atLeastOnce()).getState();
    }

    /**
     * Test 12: Frozen destination account should fail
     */
    @Test
    void testStateValidator_FrozenDestination_ShouldFail() {
        AccountState frozenState = mock(AccountState.class);
        when(frozenState.getStateName()).thenReturn("Frozen");

        when(mockDestAccount.getState()).thenReturn(frozenState);
//        when(mockDestAccount.getAccountNumber()).thenReturn("DEST001");
//        when(mockActiveState.getStateName()).thenReturn("Active");


        Transaction transaction = new Transaction(
                TransactionType.DEPOSIT,
                null,
                mockDestAccount,
                100.0,
                "Deposit to frozen"
        );

        boolean result = validatorChain.validate(transaction);

        assertFalse(result);
        assertTrue(transaction.getFailureReason().contains("not active"));
        verify(mockDestAccount, atLeastOnce()).getState();
    }

    // ========== DAILY LIMIT VALIDATOR TESTS ==========

    /**
     * Test 13: Withdrawal within daily limit should pass
     */
    @Test
    void testDailyLimitValidator_WithinLimit_ShouldPass() {
        when(mockSourceAccount.getBalance()).thenReturn(2000.0);
        when(mockSourceAccount.getState()).thenReturn(mockActiveState);
        when(mockSourceAccount.getAccountNumber()).thenReturn("SRC001");
        when(mockActiveState.getStateName()).thenReturn("Active");


        Transaction transaction = new Transaction(
                TransactionType.WITHDRAWAL,
                mockSourceAccount,
                null,
                1000.0,
                "Within limit"
        );

        boolean result = validatorChain.validate(transaction);
        assertTrue(result);
    }

    /**
     * Test 14: Multiple withdrawals exceeding daily limit should fail
     */
    @Test
    void testDailyLimitValidator_ExceedingLimit_ShouldFail() {
        when(mockSourceAccount.getBalance()).thenReturn(10000.0);
        when(mockSourceAccount.getState()).thenReturn(mockActiveState);
        when(mockSourceAccount.getAccountNumber()).thenReturn("SRC001");
        when(mockActiveState.getStateName()).thenReturn("Active");


        // First withdrawal
        TransactionProcessor tx = new TransactionProcessor();
        Transaction tx1 = new Transaction(
                TransactionType.WITHDRAWAL,
                mockSourceAccount,
                null,
                3000.0,
                "First withdrawal"
        );

        assertTrue(validatorChain.validate(tx1));

        // Second withdrawal
        Transaction tx2 = new Transaction(
                TransactionType.WITHDRAWAL,
                mockSourceAccount,
                null,
                2000.0,
                "Second withdrawal"
        );
        assertTrue(validatorChain.validate(tx2));

        // Third withdrawal - should fail
        Transaction tx3 = new Transaction(
                TransactionType.WITHDRAWAL,
                mockSourceAccount,
                null,
                500.0,
                "Third withdrawal"
        );
        boolean result = validatorChain.validate(tx3);

        assertFalse(result);
        assertTrue(tx3.getFailureReason().contains("Daily withdrawal limit exceeded"));
    }



    /**
     * Test 15: Transfer within daily limit should pass
     */
    @Test
    void testDailyLimitValidator_TransferWithinLimit_ShouldPass() {
        when(mockSourceAccount.getBalance()).thenReturn(1000.0);
        when(mockSourceAccount.getState()).thenReturn(mockActiveState);
        when(mockSourceAccount.getAccountNumber()).thenReturn("SRC001");
        when(mockDestAccount.getState()).thenReturn(mockActiveState);
//        when(mockDestAccount.getAccountNumber()).thenReturn("DEST001");
        when(mockActiveState.getStateName()).thenReturn("Active");


        Transaction transaction = new Transaction(
                TransactionType.TRANSFER,
                mockSourceAccount,
                mockDestAccount,
                500.0,
                "Transfer within limit"
        );

        boolean result = validatorChain.validate(transaction);
        assertTrue(result);
    }

    /**
     * Test 16: Deposit should skip daily limit check
     */
    @Test
    void testDailyLimitValidator_Deposit_ShouldSkip() {
        when(mockDestAccount.getState()).thenReturn(mockActiveState);
//        when(mockDestAccount.getAccountNumber()).thenReturn("DEST001");
        when(mockActiveState.getStateName()).thenReturn("Active");


        Transaction transaction = new Transaction(
                TransactionType.DEPOSIT,
                null,
                mockDestAccount,
                100000.0,
                "Large deposit"
        );

        boolean result = validatorChain.validate(transaction);
        assertTrue(result, "Deposits should skip daily limit validation");
    }

    // ========== CHAIN INTEGRATION TESTS ==========

    /**
     * Test 17: Transaction failing at first validator shouldn't reach others
     */
    @Test
    void testChain_FailAtFirstValidator_StopsChain() {
        Transaction transaction = new Transaction(
                TransactionType.DEPOSIT,
                null,
                mockDestAccount,
                -100.0,
                "Invalid amount"
        );

        boolean result = validatorChain.validate(transaction);

        assertFalse(result);
        assertTrue(transaction.getFailureReason().contains("too small"));
        verify(mockDestAccount, never()).getState();
    }

    /**
     * Test 18: Transaction passing all validators should succeed
     */
    @Test
    void testChain_PassAllValidators_ShouldSucceed() {
        when(mockSourceAccount.getBalance()).thenReturn(1000.0);
        when(mockSourceAccount.getState()).thenReturn(mockActiveState);
        when(mockSourceAccount.getAccountNumber()).thenReturn("SRC001");
        when(mockActiveState.getStateName()).thenReturn("Active");


        Transaction transaction = new Transaction(
                TransactionType.WITHDRAWAL,
                mockSourceAccount,
                null,
                100.0,
                "Valid transaction"
        );

        boolean result = validatorChain.validate(transaction);

        assertTrue(result, "Transaction passing all validators should succeed");
        assertNull(transaction.getFailureReason());
        verify(mockSourceAccount, atLeastOnce()).getBalance();
        verify(mockSourceAccount, atLeastOnce()).getState();
    }

    /**
     * Test 19: Chain can be reused for multiple transactions
     */
    @Test
    void testChain_Reusable() {
        when(mockDestAccount.getState()).thenReturn(mockActiveState);
       // when(mockDestAccount.getAccountNumber()).thenReturn("DEST001");
        when(mockActiveState.getStateName()).thenReturn("Active");


        Transaction tx1 = new Transaction(
                TransactionType.DEPOSIT,
                null,
                mockDestAccount,
                100.0,
                "First"
        );

        Transaction tx2 = new Transaction(
                TransactionType.DEPOSIT,
                null,
                mockDestAccount,
                200.0,
                "Second"
        );

        assertTrue(validatorChain.validate(tx1));
        assertTrue(validatorChain.validate(tx2));
    }

}
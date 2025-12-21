import Account.Account;
import Account.State.*;
import Account.Type.SavingAccount;
import Classes.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for Account State Pattern
 * Tests different account states: Active, Frozen, Suspended, Closed
 */
@ExtendWith(MockitoExtension.class)
class AccountStateTest {

    @Mock
    private Account mockAccount;

    private AccountState activeState;
    private AccountState frozenState;
    private AccountState suspendedState;
    private AccountState closedState;

    @BeforeEach
    void setUp() {
        activeState = new ActiveState();
        frozenState = new FrozenState();
        suspendedState = new SuspendedState();
        closedState = new ClosedState();
    }

    // ========== ACTIVE STATE TESTS ==========

    /**
     * Test 1: Active state should allow deposits
     */
    @Test
    void testActiveState_CanDeposit_ShouldReturnTrue() {
        assertTrue(activeState.canDeposit(mockAccount));
    }

    /**
     * Test 2: Active state should allow withdrawals
     */
    @Test
    void testActiveState_CanWithdraw_ShouldReturnTrue() {
        assertTrue(activeState.canWithdraw(mockAccount));
    }

    /**
     * Test 3: Active state should allow viewing balance
     */
    @Test
    void testActiveState_CanViewBalance_ShouldReturnTrue() {
        assertTrue(activeState.canViewBalance(mockAccount));
    }

    /**
     * Test 4: Active state name should be "Active"
     */
    @Test
    void testActiveState_GetStateName_ShouldReturnActive() {
        assertEquals("Active", activeState.getStateName());
    }

    // ========== FROZEN STATE TESTS ==========

    /**
     * Test 5: Frozen state should NOT allow deposits
     */
    @Test
    void testFrozenState_CanDeposit_ShouldReturnFalse() {
        assertFalse(frozenState.canDeposit(mockAccount));
    }

    /**
     * Test 6: Frozen state should NOT allow withdrawals
     */
    @Test
    void testFrozenState_CanWithdraw_ShouldReturnFalse() {
        assertFalse(frozenState.canWithdraw(mockAccount));
    }

    /**
     * Test 7: Frozen state should allow viewing balance
     */
    @Test
    void testFrozenState_CanViewBalance_ShouldReturnTrue() {
        assertTrue(frozenState.canViewBalance(mockAccount));
    }

    /**
     * Test 8: Frozen state name should be "Frozen"
     */
    @Test
    void testFrozenState_GetStateName_ShouldReturnFrozen() {
        assertEquals("Frozen", frozenState.getStateName());
    }

    // ========== SUSPENDED STATE TESTS ==========

    /**
     * Test 9: Suspended state should allow deposits
     */
    @Test
    void testSuspendedState_CanDeposit_ShouldReturnTrue() {
        assertTrue(suspendedState.canDeposit(mockAccount));
    }

    /**
     * Test 10: Suspended state should NOT allow withdrawals
     */
    @Test
    void testSuspendedState_CanWithdraw_ShouldReturnFalse() {
        assertFalse(suspendedState.canWithdraw(mockAccount));
    }

    /**
     * Test 11: Suspended state should allow viewing balance
     */
    @Test
    void testSuspendedState_CanViewBalance_ShouldReturnTrue() {
        assertTrue(suspendedState.canViewBalance(mockAccount));
    }

    /**
     * Test 12: Suspended state name should be "Suspended"
     */
    @Test
    void testSuspendedState_GetStateName_ShouldReturnSuspended() {
        assertEquals("Suspended", suspendedState.getStateName());
    }

    // ========== CLOSED STATE TESTS ==========

    /**
     * Test 13: Closed state should NOT allow deposits
     */
    @Test
    void testClosedState_CanDeposit_ShouldReturnFalse() {
        assertFalse(closedState.canDeposit(mockAccount));
    }

    /**
     * Test 14: Closed state should NOT allow withdrawals
     */
    @Test
    void testClosedState_CanWithdraw_ShouldReturnFalse() {
        assertFalse(closedState.canWithdraw(mockAccount));
    }

    /**
     * Test 15: Closed state should NOT allow viewing balance
     */
    @Test
    void testClosedState_CanViewBalance_ShouldReturnFalse() {
        assertFalse(closedState.canViewBalance(mockAccount));
    }

    /**
     * Test 16: Closed state name should be "Closed"
     */
    @Test
    void testClosedState_GetStateName_ShouldReturnClosed() {
        assertEquals("Closed", closedState.getStateName());
    }

    // ========== STATE TRANSITION TESTS ==========

    /**
     * Test 17: Account state can be changed
     */
    @Test
    void testStateTransition_FromActiveToFrozen() {
        // Arrange
        Customer customer = mock(Customer.class);
//        when(customer.getName()).thenReturn("Test User");
        
        SavingAccount account = new SavingAccount("ACC001", customer, 1000.0);
        
        // Initially Active
        assertEquals("Active", account.getState().getStateName());

        // Act - change to Frozen
        account.setState(frozenState);

        // Assert
        assertEquals("Frozen", account.getState().getStateName());
        assertFalse(account.getState().canWithdraw(account));
    }

    /**
     * Test 18: State affects account operations
     */
    @Test
    void testStateAffectsOperations() {
        // Arrange
        Customer customer = mock(Customer.class);
//        when(customer.getName()).thenReturn("Test User");
        
        SavingAccount account = new SavingAccount("ACC001", customer, 1000.0);

        // Act - Set to Frozen
        account.setState(frozenState);

        // Assert - State prevents operations
        assertFalse(account.getState().canDeposit(account));
        assertFalse(account.getState().canWithdraw(account));
        assertTrue(account.getState().canViewBalance(account));
    }

    /**
     * Test 19: Multiple state transitions
     */
    @Test
    void testMultipleStateTransitions() {
        // Arrange
        Customer customer = mock(Customer.class);
//        when(customer.getName()).thenReturn("Test User");
        
        SavingAccount account = new SavingAccount("ACC001", customer, 1000.0);

        // Active -> Suspended
        account.setState(suspendedState);
        assertEquals("Suspended", account.getState().getStateName());
        assertTrue(account.getState().canDeposit(account));
        assertFalse(account.getState().canWithdraw(account));

        // Suspended -> Frozen
        account.setState(frozenState);
        assertEquals("Frozen", account.getState().getStateName());
        assertFalse(account.getState().canDeposit(account));

        // Frozen -> Active
        account.setState(activeState);
        assertEquals("Active", account.getState().getStateName());
        assertTrue(account.getState().canWithdraw(account));
    }

    /**
     * Test 20: Closed state is terminal (typically)
     */
    @Test
    void testClosedState_IsTerminal() {
        // Arrange
        Customer customer = mock(Customer.class);
//        when(customer.getName()).thenReturn("Test User");
        
        SavingAccount account = new SavingAccount("ACC001", customer, 1000.0);

        // Act - Close the account
        account.setState(closedState);

        // Assert - No operations allowed
        assertFalse(account.getState().canDeposit(account));
        assertFalse(account.getState().canWithdraw(account));
        assertFalse(account.getState().canViewBalance(account));
        assertEquals("Closed", account.getState().getStateName());
    }
}

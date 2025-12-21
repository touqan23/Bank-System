import Account.Account;
import Account.AccountGroup;
import Classes.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Optimized Unit Tests for AccountGroup (Composite Pattern)
 * Uses mocks for child accounts to verify composite behavior
 */
@ExtendWith(MockitoExtension.class)
class AccountGroupTest {

    @Mock
    private Account mockAccount1;

    @Mock
    private Account mockAccount2;

    private Customer groupOwner;
    private AccountGroup accountGroup;

    @BeforeEach
    void setUp() {
        groupOwner = new Customer("GRP001", "Group Owner");
        accountGroup = new AccountGroup("GRP001", groupOwner, "Family Accounts");
    }

    /**
     * Test 1: Group should be marked as composite
     */
    @Test
    void testIsComposite_ShouldReturnTrue() {
        assertTrue(accountGroup.isComposite(), "AccountGroup should be composite");
    }

    /**
     * Test 2: Adding account should succeed
     */
    @Test
    void testAdd_ValidAccount_ShouldSucceed() {
        when(mockAccount1.getAccountNumber()).thenReturn("ACC001");
        when(mockAccount1.getAccountType()).thenReturn("SavingAccount");
        when(mockAccount1.isComposite()).thenReturn(false);

        accountGroup.add(mockAccount1);

        List<Account> children = accountGroup.getChildren();
        assertEquals(1, children.size());
        assertTrue(children.contains(mockAccount1));
    }

    /**
     * Test 3: Adding null account should throw exception
     */
    @Test
    void testAdd_NullAccount_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            accountGroup.add(null);
        }, "Should throw exception for null account");
    }

    /**
     * Test 4: Adding group to itself should throw exception
     */
    @Test
    void testAdd_GroupToItself_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            accountGroup.add(accountGroup);
        }, "Should not allow adding group to itself");
    }

    /**
     * Test 5: Removing existing account should succeed
     */
    @Test
    void testRemove_ExistingAccount_ShouldSucceed() {
        when(mockAccount1.getAccountNumber()).thenReturn("ACC001");
        when(mockAccount1.getAccountType()).thenReturn("SavingAccount");
        when(mockAccount1.isComposite()).thenReturn(false);

        accountGroup.add(mockAccount1);
        accountGroup.remove(mockAccount1);

        List<Account> children = accountGroup.getChildren();
        assertEquals(0, children.size());
    }

    /**
     * Test 6: Get balance should sum all child balances
     */
    @Test
    void testGetBalance_ShouldSumAllChildren() {
        when(mockAccount1.getAccountNumber()).thenReturn("ACC001");
        when(mockAccount1.getAccountType()).thenReturn("SavingAccount");
        when(mockAccount1.getBalance()).thenReturn(1000.0);
        when(mockAccount1.isComposite()).thenReturn(false);

        when(mockAccount2.getAccountNumber()).thenReturn("ACC002");
        when(mockAccount2.getAccountType()).thenReturn("CheckingAccount");
        when(mockAccount2.getBalance()).thenReturn(500.0);
        when(mockAccount2.isComposite()).thenReturn(false);

        accountGroup.add(mockAccount1);
        accountGroup.add(mockAccount2);

        double totalBalance = accountGroup.getBalance();

        assertEquals(1500.0, totalBalance, 0.001, "Should sum all child balances");
        verify(mockAccount1, atLeastOnce()).getBalance();
        verify(mockAccount2, atLeastOnce()).getBalance();
    }

    /**
     * Test 7: Deposit should distribute equally among children
     */
    @Test
    void testDeposit_ShouldDistributeEqually() {
        when(mockAccount1.getAccountNumber()).thenReturn("ACC001");
        when(mockAccount1.getAccountType()).thenReturn("SavingAccount");
        when(mockAccount1.deposite(250.0)).thenReturn(1250.0);
        when(mockAccount1.isComposite()).thenReturn(false);

        when(mockAccount2.getAccountNumber()).thenReturn("ACC002");
        when(mockAccount2.getAccountType()).thenReturn("CheckingAccount");
        when(mockAccount2.deposite(250.0)).thenReturn(750.0);
        when(mockAccount2.isComposite()).thenReturn(false);

        accountGroup.add(mockAccount1);
        accountGroup.add(mockAccount2);

        double totalDeposited = accountGroup.deposite(500.0);

        assertEquals(500.0, totalDeposited, 0.001);
        verify(mockAccount1, times(1)).deposite(250.0);
        verify(mockAccount2, times(1)).deposite(250.0);
    }

    /**
     * Test 8: Deposit to empty group should throw exception
     */
    @Test
    void testDeposit_ToEmptyGroup_ShouldThrowException() {
        assertThrows(IllegalStateException.class, () -> {
            accountGroup.deposite(500.0);
        }, "Should not allow deposit to empty group");
    }

    /**
     * Test 9: Withdraw should be proportional to balances
     */
    @Test
    void testWithdraw_ShouldBeProportional() {
        when(mockAccount1.getAccountNumber()).thenReturn("ACC001");
        when(mockAccount1.getAccountType()).thenReturn("SavingAccount");
        when(mockAccount1.getBalance()).thenReturn(1000.0);
        when(mockAccount1.withdraw(200.0)).thenReturn(800.0);
        when(mockAccount1.isComposite()).thenReturn(false);

        when(mockAccount2.getAccountNumber()).thenReturn("ACC002");
        when(mockAccount2.getAccountType()).thenReturn("CheckingAccount");
        when(mockAccount2.getBalance()).thenReturn(500.0);
        when(mockAccount2.withdraw(100.0)).thenReturn(400.0);
        when(mockAccount2.isComposite()).thenReturn(false);

        accountGroup.add(mockAccount1);
        accountGroup.add(mockAccount2);

        double totalWithdrawn = accountGroup.withdraw(300.0);

        assertEquals(300.0, totalWithdrawn, 0.001);
        verify(mockAccount1, times(1)).withdraw(200.0);
        verify(mockAccount2, times(1)).withdraw(100.0);
    }

    /**
     * Test 10: Withdraw from empty group should throw exception
     */
    @Test
    void testWithdraw_FromEmptyGroup_ShouldThrowException() {
        assertThrows(IllegalStateException.class, () -> {
            accountGroup.withdraw(100.0);
        }, "Should not allow withdrawal from empty group");
    }

    /**
     * Test 11: Withdraw more than total balance should throw exception
     */
    @Test
    void testWithdraw_MoreThanBalance_ShouldThrowException(){
    }
}
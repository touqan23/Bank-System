package Classes.Reports;

import Classes.Authorization;
import Classes.Role;
import Classes.User;
import Classes.Reports.strategy.ReportDataStrategy;

public abstract class ReportTemplate {

    protected ReportDataStrategy strategy;

    public final void generate(User actor) {
        try {
            Authorization.requireRole(actor, Role.ADMIN);

            printHeader();
            strategy.collect();
            strategy.print();
            printFooter();

        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }
    }

    protected abstract String getTitle();

    protected void printHeader() {
        System.out.println("\n=================================");
        System.out.println("REPORT: " + getTitle());
        System.out.println("=================================\n");
    }

    protected void printFooter() {
        System.out.println("\n========== END REPORT ==========\n");
    }
}

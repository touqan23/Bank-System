package Classes.Reports;

import Classes.Reports.strategy.ReportDataStrategy;

public class AdminReport extends ReportTemplate {

    public AdminReport(ReportDataStrategy strategy) {
        this.strategy = strategy;
    }

    @Override
    protected String getTitle() {
        return "ADMIN REPORT";
    }
}

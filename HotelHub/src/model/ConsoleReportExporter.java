package model;

public final class ConsoleReportExporter implements ReportExporter {
    @Override public void export(MonthlyReport report) {
        System.out.println("Monthly report: " + report.month());
        System.out.println("Occupancy rate: " + report.occupancyRatePercent() + "%");
        System.out.println("Booked room-nights: " + report.bookedRoomNights());
        System.out.println("Revenue: " + report.revenue());
    }
}

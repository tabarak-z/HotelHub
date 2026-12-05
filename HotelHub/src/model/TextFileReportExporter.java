package model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class TextFileReportExporter implements ReportExporter {
    private final Path outputDirectory;
    public TextFileReportExporter(Path outputDirectory) { this.outputDirectory = outputDirectory; }
    @Override public void export(MonthlyReport report) {
        try {
            Files.createDirectories(outputDirectory);
            Path file = outputDirectory.resolve("monthly-report-" + report.month() + ".txt");
            String content = "Monthly report: " + report.month() + System.lineSeparator() +
                    "Occupancy rate: " + report.occupancyRatePercent() + "%" + System.lineSeparator() +
                    "Booked room-nights: " + report.bookedRoomNights() + System.lineSeparator() +
                    "Revenue: " + report.revenue() + System.lineSeparator();
            Files.writeString(file, content);
            System.out.println("Report exported to " + file.toAbsolutePath());
        } catch (IOException ex) {
            throw new IllegalStateException("Could not export monthly report", ex);
        }
    }
}

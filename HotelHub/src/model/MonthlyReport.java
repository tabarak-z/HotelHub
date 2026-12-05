package model;

import java.math.BigDecimal;
import java.time.YearMonth;

public record MonthlyReport(YearMonth month, BigDecimal occupancyRatePercent,
                            long bookedRoomNights, Money revenue) { }

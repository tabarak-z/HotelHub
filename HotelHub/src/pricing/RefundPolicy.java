package pricing;

import model.*;
import java.time.LocalDate;

public interface RefundPolicy {

    Money refund(Booking b, LocalDate today);
}

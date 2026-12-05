package pricing;

import model.Booking;
import model.MembershipLevel;
import model.Money;
import java.time.LocalDate;
import java.util.Map;

public final class RefundService {
    private final Map<MembershipLevel, RefundPolicy> policies;
    public RefundService(RefundPolicy standard, RefundPolicy gold) {
        this.policies = Map.of(MembershipLevel.REGULAR, standard,
                MembershipLevel.SILVER, standard, MembershipLevel.GOLD, gold);
    }
    public Money calculate(Booking booking, LocalDate today) {
        return policies.get(booking.getGuest().membershipLevel()).calculate(booking, today);
    }
}
package service;

import pricing.RefundPolicy;
import model.*;
import java.time.LocalDate;

public final class RefundService {

    private final RefundPolicy policy;

    public RefundService(RefundPolicy p) {
        policy = p;
    }

    public Money calculate(Booking b, LocalDate d) {
        return policy.refund(b, d);
    }
}

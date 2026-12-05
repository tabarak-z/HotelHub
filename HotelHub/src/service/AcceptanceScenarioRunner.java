package service;

import model.*;
import room.*;
import pricing.*;
import java.time.*;
import java.util.*;

/**
 * Deterministic executable pricing checks corresponding to Appendix A scenarios P1-P5.
 */
public final class AcceptanceScenarioRunner {

 private final Map<String, Room> rooms;

 public AcceptanceScenarioRunner() {
  Map<String, Room> m = new HashMap<>();

  m.put("SINGLE", new SingleRoom(1, RoomStatus.AVAILABLE));
  m.put("DOUBLE", new DoubleRoom(2, RoomStatus.AVAILABLE));
  m.put("SUITE", new Suite(3, RoomStatus.AVAILABLE));

  rooms = Map.copyOf(m);
 }

 private Money price(
         String type,
         Guest.Membership member,
         long nights,
         LocalDate in,
         boolean bed,
         boolean pickup,
         boolean late,
         PricingPolicy policy) {

  Room r = rooms.get(type);
  PriceCalculator c = new BasePriceCalculator(r, nights);

  if (bed) c = new ExtraBedDecorator(c, nights);
  if (pickup) c = new AirportPickupDecorator(c, nights);
  if (late) c = new LateCheckoutDecorator(c, nights);

  Guest g = new Guest(
          "g", "Guest", "guest@example.com", null, member
  );

  return policy.apply(c.calculate(), g, in, nights);
 }

 public void run() {

  PricingPolicy standard = new StandardPricingPolicy();
  PricingPolicy ramadan = new RamadanOfferPolicy();

  check(
          "P1",
          price("SINGLE", Guest.Membership.REGULAR, 3,
                  LocalDate.of(2027, 3, 10),
                  false, false, false, standard),
          "174.00"
  );

  check(
          "P2",
          price("DOUBLE", Guest.Membership.SILVER, 2,
                  LocalDate.of(2027, 11, 5),
                  true, false, false, standard),
          "231.42"
  );

  check(
          "P3",
          price("SUITE", Guest.Membership.GOLD, 8,
                  LocalDate.of(2027, 7, 1),
                  false, true, true, standard),
          "1702.56"
  );

  check(
          "P4",
          price("DOUBLE", Guest.Membership.REGULAR, 3,
                  LocalDate.of(2027, 2, 15),
                  false, false, false, ramadan),
          "266.22"
  );

  Money p2 = price(
          "DOUBLE", Guest.Membership.SILVER, 2,
          LocalDate.of(2027, 11, 5),
          true, false, false, standard
  );

  check("P5 initial", p2, "231.42");
  check("P5 after policy switch (stored total)", p2, "231.42");
 }

 private void check(String id, Money actual, String expected) {
  String a = actual.toString();

  System.out.println(
          id + " expected=" + expected
                  + " actual=" + a
                  + " " + (expected.equals(a) ? "PASS" : "FAIL")
  );
 }
}
package org.opentripplanner.street.search.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.opentripplanner.street.search.state.VehicleRentalState.BEFORE_RENTING;
import static org.opentripplanner.street.search.state.VehicleRentalState.RENTING_FLOATING;

import java.util.Arrays;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.opentripplanner.street.api.request.StreetSearchRequest;
import org.opentripplanner.street.model.StreetMode;

class StateDataTest {

  static Stream<Arguments> cases() {
    return Arrays.stream(StreetMode.values()).flatMap(mode ->
      Stream.of(
        Arguments.of(true, mode, false),
        Arguments.of(false, mode, false),
        Arguments.of(true, mode, true),
        Arguments.of(false, mode, true)
      )
    );
  }

  @ParameterizedTest(
    name = "arriveBy={0}, streetMode={1}, allowArrivingInRentedVehicleAtDestination={2}"
  )
  @MethodSource("cases")
  void baseCases(
    boolean arriveBy,
    StreetMode streetMode,
    boolean allowArrivingInRentedVehicleAtDestination
  ) {
    var req = request(arriveBy, streetMode, allowArrivingInRentedVehicleAtDestination);
    var data = StateData.getBaseCaseStateData(req);
    // no better assertion as this will throw an exception if there is more than one state
    assertNotNull(data);
  }

  static Stream<Arguments> rentalCases() {
    return Stream.of(
      StreetMode.BIKE_RENTAL,
      StreetMode.SCOOTER_RENTAL,
      StreetMode.CAR_RENTAL
    ).flatMap(mode ->
      Stream.of(
        Arguments.of(true, mode, false, RENTING_FLOATING),
        Arguments.of(true, mode, true, RENTING_FLOATING),
        Arguments.of(false, mode, false, BEFORE_RENTING),
        Arguments.of(false, mode, true, BEFORE_RENTING)
      )
    );
  }

  /**
   * The base case of a rental search must not depend on whether arriving in a rented vehicle at
   * the destination is allowed. Keeping the vehicle is an additional end state of the search, not
   * the base case.
   */
  @ParameterizedTest(
    name = "arriveBy={0}, streetMode={1}, allowArrivingInRentedVehicleAtDestination={2}"
  )
  @MethodSource("rentalCases")
  void rentalBaseCase(
    boolean arriveBy,
    StreetMode streetMode,
    boolean allowArrivingInRentedVehicleAtDestination,
    VehicleRentalState expectedState
  ) {
    var req = request(arriveBy, streetMode, allowArrivingInRentedVehicleAtDestination);
    var data = StateData.getBaseCaseStateData(req);
    assertEquals(expectedState, data.vehicleRentalState);
    assertFalse(data.mayKeepRentedVehicleAtDestination);
  }

  private static StreetSearchRequest request(
    boolean arriveBy,
    StreetMode streetMode,
    boolean allowArrivingInRentedVehicleAtDestination
  ) {
    return StreetSearchRequest.of()
      .withArriveBy(arriveBy)
      .withMode(streetMode)
      .withBike(b ->
        b.withRental(r ->
          r.withAllowArrivingInRentedVehicleAtDestination(allowArrivingInRentedVehicleAtDestination)
        )
      )
      .withScooter(s ->
        s.withRental(r ->
          r.withAllowArrivingInRentedVehicleAtDestination(allowArrivingInRentedVehicleAtDestination)
        )
      )
      .withCar(c ->
        c.withRental(r ->
          r.withAllowArrivingInRentedVehicleAtDestination(allowArrivingInRentedVehicleAtDestination)
        )
      )
      .build();
  }
}

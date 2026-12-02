package com.example.travelo_backend;

import com.example.travelo_backend.controller.FlightController;
import com.example.travelo_backend.model.Flight;
import com.example.travelo_backend.service.FlightService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FlightControllerTest {

    @Mock
    private FlightService flightService;

    @InjectMocks
    private FlightController flightController;

    @Test
    void testSearchOneWayFlights() {
        Date departureDate = new Date();
        Flight flight = new Flight();
        flight.setDepartureCity("Casablanca");
        flight.setArrivalCity("Paris");
        flight.setCompany("Royal Air Maroc");
        flight.setPrice(new BigDecimal("2500.00"));
        flight.setDepartureTime(LocalTime.of(10, 30));
        flight.setArrivalTime(LocalTime.of(13, 45));

        when(flightService.searchOneWayFlights("Casablanca", "Paris", departureDate))
                .thenReturn(List.of(flight));

        ResponseEntity<?> response = flightController.searchFlights("Casablanca", "Paris", departureDate, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<?> flights = (List<?>) response.getBody();
        assertNotNull(flights);
        assertEquals(1, flights.size());
    }

    @Test
    void testSearchRoundTripFlights() {
        Date departureDate = new Date();
        Date returnDate = new Date();

        Flight outbound = new Flight();
        outbound.setDepartureCity("Rabat");
        outbound.setArrivalCity("Madrid");

        Flight inbound = new Flight();
        inbound.setDepartureCity("Madrid");
        inbound.setArrivalCity("Rabat");

        when(flightService.searchOneWayFlights("Rabat", "Madrid", departureDate))
                .thenReturn(List.of(outbound));
        when(flightService.searchReturnFlights("Rabat", "Madrid", returnDate))
                .thenReturn(List.of(inbound));

        ResponseEntity<?> response = flightController.searchFlights("Rabat", "Madrid", departureDate, returnDate);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertNotNull(body);
        assertTrue(body.containsKey("oneWayFlights"));
        assertTrue(body.containsKey("returnFlights"));
    }
}
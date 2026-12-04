package com.example.travelo_backend.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.example.travelo_backend.model.Flight;

// Teste la couche DAO avec une vraie base H2 en memoire
@DataJpaTest
class FlightRepositoryTest {

    @Autowired
    private FlightRepository flightRepository;

    private Date date;

    // Execute avant chaque test : on enregistre un vol Rabat -> Paris
    @BeforeEach
    void setUp() throws ParseException {
        date = new SimpleDateFormat("yyyy-MM-dd").parse("2026-12-20");

        Flight flight = new Flight();
        flight.setDepartureCity("Rabat");
        flight.setDepartureAirport("RBA");
        flight.setArrivalCity("Paris");
        flight.setArrivalAirport("CDG");
        flight.setDate(date);
        flightRepository.save(flight);
    }

    @Test
    void findOneWayFlightsRetourneLeVolCorrespondant() {
        List<Flight> flights = flightRepository.findOneWayFlights("Rabat", "Paris", date);

        assertEquals(1, flights.size());
        assertEquals("CDG", flights.get(0).getArrivalAirport());
    }

    @Test
    void findOneWayFlightsNeRetourneRienPourUneAutreDestination() {
        List<Flight> flights = flightRepository.findOneWayFlights("Rabat", "Madrid", date);

        assertTrue(flights.isEmpty());
    }
}

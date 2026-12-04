package com.example.travelo_backend.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.travelo_backend.model.Flight;
import com.example.travelo_backend.service.FlightService;

// Teste la couche Controller seule : le service est simule par Mockito
@WebMvcTest(FlightController.class)
class FlightControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FlightService flightService;

    @Test
    void searchRetourneLesVolsEnJson() throws Exception {
        Date date = new SimpleDateFormat("yyyy-MM-dd").parse("2026-12-20");
        Flight flight = new Flight();
        flight.setDepartureCity("Rabat");
        flight.setArrivalCity("Paris");

        when(flightService.searchOneWayFlights("Rabat", "Paris", date))
                .thenReturn(List.of(flight));

        mockMvc.perform(get("/api/flights/search")
                        .param("from", "Rabat")
                        .param("to", "Paris")
                        .param("departureDate", "2026-12-20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].departureCity").value("Rabat"))
                .andExpect(jsonPath("$[0].arrivalCity").value("Paris"));
    }
}
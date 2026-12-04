package com.example.travelo_backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.travelo_backend.model.Seat;
import com.example.travelo_backend.repository.FlightRepository;
import com.example.travelo_backend.repository.PassengerRepository;
import com.example.travelo_backend.repository.ReservationRepository;
import com.example.travelo_backend.repository.SeatRepository;

@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PassengerRepository passengerRepository;

    @MockitoBean
    private FlightRepository flightRepository;

    @MockitoBean
    private SeatRepository seatRepository;

    @MockitoBean
    private ReservationRepository reservationRepository;

    @Test
    void reserverUnSiegeDejaPrisRetourne409() throws Exception {
        Seat seat = new Seat();
        seat.setA1("taken");
        when(seatRepository.findById(1L)).thenReturn(Optional.of(seat));

        String body = """
                {"flightId": 1, "seatName": "a1",
                 "passenger": {"firstName": "Sara", "familyName": "Alami"}}
                """;

        mockMvc.perform(post("/api/reservations/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict());

        // Aucune reservation ne doit etre enregistree
        verify(reservationRepository, never()).save(any());
    }
}

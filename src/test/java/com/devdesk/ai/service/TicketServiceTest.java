
package com.devdesk.ai.service;

import com.devdesk.ai.dto.CreateTicketRequest;
import com.devdesk.ai.dto.TicketResponse;
import com.devdesk.ai.entity.Ticket;
import com.devdesk.ai.entity.TicketPriority;
import com.devdesk.ai.entity.TicketStatus;
import com.devdesk.ai.exception.TicketNotFoundException;
import com.devdesk.ai.repository.TicketRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Query;
import java.util.List;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private TicketService ticketService;

    private CreateTicketRequest createRequest;
    private Ticket savedTicket;

    @BeforeEach
    void setUp() {

        createRequest = new CreateTicketRequest();
        createRequest.setTitle("Login API failure");
        createRequest.setDescription("Login API returns 500");
        createRequest.setCategory("Backend");
        createRequest.setPriority(TicketPriority.HIGH);

        savedTicket = new Ticket();
        savedTicket.setId("ticket-101");
        savedTicket.setTitle("Login API failure");
        savedTicket.setDescription("Login API returns 500");
        savedTicket.setCategory("Backend");
        savedTicket.setPriority(TicketPriority.HIGH);
        savedTicket.setStatus(TicketStatus.OPEN);
    }

    @Test
    void createTicket_shouldSaveAndReturnResponse() {

        when(ticketRepository.save(any(Ticket.class)))
                .thenReturn(savedTicket);

        TicketResponse response =
                ticketService.createTicket(createRequest);

        assertNotNull(response);
        assertEquals("ticket-101", response.getId());
        assertEquals("Login API failure", response.getTitle());
        assertEquals(TicketPriority.HIGH, response.getPriority());
        assertEquals(TicketStatus.OPEN, response.getStatus());

        verify(ticketRepository, times(1))
                .save(any(Ticket.class));
    }

    @Test
    void getTicketById_shouldReturnTicket_whenTicketExists() {

        when(ticketRepository.findById("ticket-101"))
                .thenReturn(Optional.of(savedTicket));

        TicketResponse response =
                ticketService.getTicketById("ticket-101");

        assertNotNull(response);
        assertEquals("ticket-101", response.getId());
        assertEquals("Login API failure", response.getTitle());

        verify(ticketRepository, times(1))
                .findById("ticket-101");
    }

    @Test
    void getTicketById_shouldThrowException_whenTicketDoesNotExist() {

        when(ticketRepository.findById("invalid-id"))
                .thenReturn(Optional.empty());

        assertThrows(
                TicketNotFoundException.class,
                () -> ticketService.getTicketById("invalid-id")
        );

        verify(ticketRepository, times(1))
                .findById("invalid-id");
    }

    @Test
    void getAllTickets_shouldReturnAllTickets() {

        Ticket secondTicket = new Ticket();
        secondTicket.setId("ticket-102");
        secondTicket.setTitle("Payment API failure");
        secondTicket.setDescription("Payment API timeout");
        secondTicket.setCategory("Backend");
        secondTicket.setPriority(TicketPriority.MEDIUM);
        secondTicket.setStatus(TicketStatus.OPEN);

        when(ticketRepository.findAll())
                .thenReturn(java.util.List.of(savedTicket, secondTicket));

        java.util.List<TicketResponse> responses =
                ticketService.getAllTickets();

        assertEquals(2, responses.size());
        assertEquals("ticket-101", responses.get(0).getId());
        assertEquals("ticket-102", responses.get(1).getId());

        verify(ticketRepository, times(1)).findAll();
    }

    @Test
    void updateTicket_shouldUpdateAndReturnResponse() {

        com.devdesk.ai.dto.UpdateTicketRequest updateRequest =
                new com.devdesk.ai.dto.UpdateTicketRequest();

        updateRequest.setTitle("Updated Login API");
        updateRequest.setDescription("Login API issue fixed partially");
        updateRequest.setCategory("Authentication");
        updateRequest.setPriority(TicketPriority.CRITICAL);

        when(ticketRepository.findById("ticket-101"))
                .thenReturn(Optional.of(savedTicket));

        when(ticketRepository.save(any(Ticket.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TicketResponse response =
                ticketService.updateTicket("ticket-101", updateRequest);

        assertEquals("Updated Login API", response.getTitle());
        assertEquals("Authentication", response.getCategory());
        assertEquals(TicketPriority.CRITICAL, response.getPriority());

        // Status should remain unchanged during update
        assertEquals(TicketStatus.OPEN, response.getStatus());

        verify(ticketRepository).findById("ticket-101");
        verify(ticketRepository).save(any(Ticket.class));
    }

    @Test
    void updateTicket_shouldThrowException_whenTicketDoesNotExist() {

        com.devdesk.ai.dto.UpdateTicketRequest updateRequest =
                new com.devdesk.ai.dto.UpdateTicketRequest();

        when(ticketRepository.findById("invalid-id"))
                .thenReturn(Optional.empty());

        assertThrows(
                TicketNotFoundException.class,
                () -> ticketService.updateTicket("invalid-id", updateRequest)
        );

        verify(ticketRepository).findById("invalid-id");
        verify(ticketRepository, never()).save(any(Ticket.class));
    }

    @Test
    void deleteTicket_shouldDelete_whenTicketExists() {

        when(ticketRepository.findById("ticket-101"))
                .thenReturn(Optional.of(savedTicket));

        ticketService.deleteTicket("ticket-101");

        verify(ticketRepository).findById("ticket-101");
        verify(ticketRepository).delete(savedTicket);
    }

    @Test
    void deleteTicket_shouldThrowException_whenTicketDoesNotExist() {

        when(ticketRepository.findById("invalid-id"))
                .thenReturn(Optional.empty());

        assertThrows(
                TicketNotFoundException.class,
                () -> ticketService.deleteTicket("invalid-id")
        );

        verify(ticketRepository).findById("invalid-id");
        verify(ticketRepository, never()).delete(any(Ticket.class));
    }

    @Test
    void searchTickets_shouldReturnPaginatedResults() {

        when(mongoTemplate.count(any(Query.class), eq(Ticket.class)))
                .thenReturn(15L);

        when(mongoTemplate.find(
                any(Query.class),
                eq(Ticket.class)))
                .thenReturn(List.of(savedTicket));

        Page<TicketResponse> response =
                ticketService.searchTickets(
                        null,
                        null,
                        null,
                        0,
                        10,
                        "createdAt",
                        Sort.Direction.DESC
                );

        assertEquals(1, response.getContent().size());
        assertEquals(15L, response.getTotalElements());
        assertEquals(2, response.getTotalPages());
        assertEquals(0, response.getNumber());
        assertEquals(10, response.getSize());

        verify(mongoTemplate).count(any(Query.class), eq(Ticket.class));
        verify(mongoTemplate).find(any(Query.class), eq(Ticket.class));
    }

    @Test
    void searchTickets_shouldReturnResultsWithStatusAndPriorityFilters() {

        when(mongoTemplate.count(any(Query.class), eq(Ticket.class)))
                .thenReturn(1L);

        when(mongoTemplate.find(any(Query.class), eq(Ticket.class)))
                .thenReturn(List.of(savedTicket));

        Page<TicketResponse> response =
                ticketService.searchTickets(
                        TicketStatus.OPEN,
                        TicketPriority.HIGH,
                        null,
                        0,
                        10,
                        "createdAt",
                        Sort.Direction.DESC
                );

        assertEquals(1, response.getContent().size());
        assertEquals(TicketStatus.OPEN, response.getContent().get(0).getStatus());
        assertEquals(TicketPriority.HIGH, response.getContent().get(0).getPriority());

        verify(mongoTemplate).count(any(Query.class), eq(Ticket.class));
        verify(mongoTemplate).find(any(Query.class), eq(Ticket.class));
    }

    @Test
    void searchTickets_shouldReturnResultsWithCategoryFilter() {

        when(mongoTemplate.count(any(Query.class), eq(Ticket.class)))
                .thenReturn(1L);

        when(mongoTemplate.find(any(Query.class), eq(Ticket.class)))
                .thenReturn(List.of(savedTicket));

        Page<TicketResponse> response =
                ticketService.searchTickets(
                        null,
                        null,
                        "Backend",
                        0,
                        10,
                        "createdAt",
                        Sort.Direction.DESC
                );

        assertEquals(1, response.getContent().size());
        assertEquals("Backend", response.getContent().get(0).getCategory());

        verify(mongoTemplate).count(any(Query.class), eq(Ticket.class));
        verify(mongoTemplate).find(any(Query.class), eq(Ticket.class));
    }

    @Test
    void searchTickets_shouldThrowException_whenPageIsNegative() {

        assertThrows(
                IllegalArgumentException.class,
                () -> ticketService.searchTickets(
                        null, null, null,
                        -1, 10, "createdAt", Sort.Direction.DESC
                )
        );

        verifyNoInteractions(mongoTemplate);
    }

    @Test
    void searchTickets_shouldThrowException_whenPageSizeIsInvalid() {

        assertThrows(
                IllegalArgumentException.class,
                () -> ticketService.searchTickets(
                        null, null, null,
                        0, 0, "createdAt", Sort.Direction.DESC
                )
        );

        verifyNoInteractions(mongoTemplate);
    }

    @Test
    void searchTickets_shouldThrowException_whenSortFieldIsInvalid() {

        assertThrows(
                IllegalArgumentException.class,
                () -> ticketService.searchTickets(
                        null, null, null,
                        0, 10, "invalidField", Sort.Direction.DESC
                )
        );

        verifyNoInteractions(mongoTemplate);
    }


}

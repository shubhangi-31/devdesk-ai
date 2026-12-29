package com.devdesk.ai.controller;

import com.devdesk.ai.dto.CreateTicketRequest;
import com.devdesk.ai.dto.TicketResponse;
import com.devdesk.ai.dto.UpdateTicketRequest;
import com.devdesk.ai.entity.TicketPriority;
import com.devdesk.ai.entity.TicketStatus;
import com.devdesk.ai.service.TicketService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Ticket Management",
        description = "APIs for creating, retrieving, updating and deleting tickets"
)
@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @Operation(
            summary = "Create a ticket",
            description = "Creates a new support ticket"
    )
    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(
            @Valid @RequestBody CreateTicketRequest request) {

        TicketResponse createdTicket = ticketService.createTicket(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdTicket);
    }

    @Operation(
            summary = "Retrieve all tickets",
            description = "Fetches all tickets available in the system, including their details, priority, status and creation timestamp."
    )
    @GetMapping
    public ResponseEntity<List<TicketResponse>> getAllTickets() {

        List<TicketResponse> tickets = ticketService.getAllTickets();

        return ResponseEntity.ok(tickets);
    }

    @Operation(
            summary = "Retrieve ticket by ID",
            description = "Fetches the details of a specific ticket using its unique ticket ID. Returns a 404 response if the ticket does not exist."
    )
    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> getTicketById(
            @PathVariable String id) {

        TicketResponse ticket = ticketService.getTicketById(id);

        return ResponseEntity.ok(ticket);
    }

    @Operation(
            summary = "Update an existing ticket",
            description = "Updates the details of an existing ticket, including its title, description, category and priority, using the ticket ID."
    )
    @PutMapping("/{id}")
    public ResponseEntity<TicketResponse> updateTicket(
            @PathVariable String id,
            @Valid @RequestBody UpdateTicketRequest request) {

        TicketResponse updatedTicket =
                ticketService.updateTicket(id, request);

        return ResponseEntity.ok(updatedTicket);
    }

    @Operation(
            summary = "Delete a ticket",
            description = "Permanently deletes a ticket from the system using its unique ticket ID. Returns a 404 response if the ticket does not exist."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTicket(@PathVariable String id) {

        ticketService.deleteTicket(id);

        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Search and filter tickets",
            description = "Searches tickets using optional filters such as status, priority and category. Supports pagination and sorting to retrieve specific ticket records efficiently."
    )
    @GetMapping("/search")
    public ResponseEntity<Page<TicketResponse>> searchTickets(

            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketPriority priority,
            @RequestParam(required = false) String category,

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,

            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction direction) {

        Page<TicketResponse> tickets = ticketService.searchTickets(
                status, priority, category,
                page, size, sortBy, direction
        );

        return ResponseEntity.ok(tickets);
    }
}
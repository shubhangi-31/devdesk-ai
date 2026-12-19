
package com.devdesk.ai.service;

import com.devdesk.ai.dto.CreateTicketRequest;
import com.devdesk.ai.dto.TicketResponse;
import com.devdesk.ai.dto.UpdateTicketRequest;
import com.devdesk.ai.entity.Ticket;
import com.devdesk.ai.entity.TicketPriority;
import com.devdesk.ai.entity.TicketStatus;
import com.devdesk.ai.exception.TicketNotFoundException;
import com.devdesk.ai.repository.TicketRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final MongoTemplate mongoTemplate;

    public TicketService(
            TicketRepository ticketRepository,
            MongoTemplate mongoTemplate) {
        this.ticketRepository = ticketRepository;
        this.mongoTemplate = mongoTemplate;
    }

    // Create ticket
    public TicketResponse createTicket(CreateTicketRequest request) {

        Ticket ticket = new Ticket();
        ticket.setTitle(request.getTitle());
        ticket.setDescription(request.getDescription());
        ticket.setCategory(request.getCategory());
        ticket.setPriority(request.getPriority());
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setCreatedAt(LocalDateTime.now());

        Ticket savedTicket = ticketRepository.save(ticket);

        return mapToResponse(savedTicket);
    }

    // Get all tickets
    public List<TicketResponse> getAllTickets() {

        return ticketRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get ticket by ID
    public TicketResponse getTicketById(String id) {

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() ->
                        new TicketNotFoundException(
                                "Ticket not found with id: " + id));

        return mapToResponse(ticket);
    }

    // Update ticket
    public TicketResponse updateTicket(
            String id,
            UpdateTicketRequest request) {

        Ticket existingTicket = ticketRepository.findById(id)
                .orElseThrow(() ->
                        new TicketNotFoundException(
                                "Ticket not found with id: " + id));

        existingTicket.setTitle(request.getTitle());
        existingTicket.setDescription(request.getDescription());
        existingTicket.setCategory(request.getCategory());
        existingTicket.setPriority(request.getPriority());

        Ticket updatedTicket = ticketRepository.save(existingTicket);

        return mapToResponse(updatedTicket);
    }

    // Delete ticket
    public void deleteTicket(String id) {

        Ticket existingTicket = ticketRepository.findById(id)
                .orElseThrow(() ->
                        new TicketNotFoundException(
                                "Ticket not found with id: " + id));

        ticketRepository.delete(existingTicket);
    }

    // Search tickets with filters and pagination
    public Page<TicketResponse> searchTickets(
            TicketStatus status,
            TicketPriority priority,
            String category,
            int page,
            int size,
            String sortBy,
            Sort.Direction direction) {

        // Validate pagination
        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        // Validate sorting field
        List<String> allowedSortFields = List.of(
                "createdAt",
                "title",
                "priority",
                "status"
        );

        if (sortBy == null || !allowedSortFields.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sort field: " + sortBy);
        }

        if (direction == null) {
            throw new IllegalArgumentException(
                    "Sort direction cannot be null");
        }

        // Build MongoDB query dynamically
        Query query = new Query();

        if (status != null) {
            query.addCriteria(
                    Criteria.where("status").is(status));
        }

        if (priority != null) {
            query.addCriteria(
                    Criteria.where("priority").is(priority));
        }

        if (category != null && !category.isBlank()) {
            query.addCriteria(
                    Criteria.where("category").is(category));
        }

        // Create pagination and sorting configuration
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(direction, sortBy)
        );

        // Get total matching records before pagination
        long total = mongoTemplate.count(
                query,
                Ticket.class
        );

        // Fetch only the requested page
        List<Ticket> tickets = mongoTemplate.find(
                query.with(pageable),
                Ticket.class
        );

        // Convert entities to response DTOs
        List<TicketResponse> responses = tickets.stream()
                .map(this::mapToResponse)
                .toList();

        return new PageImpl<>(
                responses,
                pageable,
                total
        );
    }

    // Entity to Response DTO mapping
    private TicketResponse mapToResponse(Ticket ticket) {

        TicketResponse response = new TicketResponse();

        response.setId(ticket.getId());
        response.setTitle(ticket.getTitle());
        response.setDescription(ticket.getDescription());
        response.setCategory(ticket.getCategory());
        response.setPriority(ticket.getPriority());
        response.setStatus(ticket.getStatus());
        response.setCreatedAt(ticket.getCreatedAt());

        return response;
    }
}

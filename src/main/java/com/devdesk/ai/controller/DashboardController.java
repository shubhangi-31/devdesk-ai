
package com.devdesk.ai.controller;

import com.devdesk.ai.service.TicketService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class DashboardController {

    private final TicketService ticketService;

    public DashboardController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        var tickets = ticketService.getAllTickets();

        long totalTickets = tickets.size();

        long openTickets = tickets.stream()
                .filter(ticket -> ticket.getStatus().name().equals("OPEN"))
                .count();

        long criticalTickets = tickets.stream()
                .filter(ticket -> ticket.getPriority().name().equals("CRITICAL"))
                .count();

        model.addAttribute("totalTickets", totalTickets);
        model.addAttribute("openTickets", openTickets);
        model.addAttribute("criticalTickets", criticalTickets);
        model.addAttribute("recentTickets", tickets.stream().limit(5).toList());

        return "dashboard";
    }

    @GetMapping("/tickets")
    public String ticketsPage(Model model) {
        model.addAttribute("tickets", ticketService.getAllTickets());
        return "tickets";
    }

    @GetMapping("/tickets/new")
    public String createTicketPage() {
        return "create-ticket";
    }

    @GetMapping("/tickets/{id}")
    public String ticketDetails(@PathVariable String id, Model model) {
        model.addAttribute("ticket", ticketService.getTicketById(id));
        return "ticket-details";
    }

    @GetMapping("/tickets/{id}/edit")
    public String editTicketPage(@PathVariable String id, Model model) {
        model.addAttribute("ticket", ticketService.getTicketById(id));
        return "edit-ticket";
    }
}

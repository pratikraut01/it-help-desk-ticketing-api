package com.helpdesk.controller;

import com.helpdesk.model.Ticket;
import com.helpdesk.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @PostMapping
    public ResponseEntity<Ticket> create(@RequestBody Ticket ticket, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ticketService.create(ticket, auth.getName()));
    }

    @GetMapping
    public List<Ticket> list(Authentication auth) {
        return ticketService.listForUser(auth.getName());
    }

    @GetMapping("/{id}")
    public Ticket get(@PathVariable Long id, Authentication auth) {
        return ticketService.getById(id, auth.getName());
    }

    @PostMapping("/{id}/assign/{agentId}")
    public ResponseEntity<?> assign(@PathVariable Long id, @PathVariable Long agentId, Authentication auth) {
        try {
            return ResponseEntity.ok(ticketService.assign(id, agentId, auth.getName()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }
}

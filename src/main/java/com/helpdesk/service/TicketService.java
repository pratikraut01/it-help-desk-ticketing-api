package com.helpdesk.service;

import com.helpdesk.model.Ticket;
import com.helpdesk.model.User;
import com.helpdesk.repository.TicketRepository;
import com.helpdesk.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    @Value("${app.sla.high-hours:4}")
    private long highHours;
    @Value("${app.sla.medium-hours:24}")
    private long mediumHours;
    @Value("${app.sla.low-hours:72}")
    private long lowHours;

    @Transactional
    public Ticket create(Ticket ticket, String username) {
        User creator = userRepository.findByUsername(username).orElseThrow();
        ticket.setCreatedBy(creator);
        ticket.setSlaDeadline(calculateSla(ticket.getPriority()));
        return ticketRepository.save(ticket);
    }

    @Transactional(readOnly = true)
    public List<Ticket> listForUser(String username) {
        User user = userRepository.findByUsername(username).orElseThrow();
        if (user.getRole() == User.Role.USER) {
            return ticketRepository.findByCreatedByIdWithComments(user.getId());
        }
        return ticketRepository.findAllWithComments(); // JOIN FETCH - 1 query
    }

    @Transactional(readOnly = true)
    public Ticket getById(Long id, String username) {
        Ticket ticket = ticketRepository.findByIdWithComments(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        checkOwnership(ticket, username);
        return ticket;
    }

    @Transactional
    public Ticket assign(Long ticketId, Long agentId, String requester) {
        User requesterUser = userRepository.findByUsername(requester).orElseThrow();
        if (requesterUser.getRole() == User.Role.USER) {
            throw new AccessDeniedException("Only Agent or Admin can assign tickets");
        }
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        if (ticket.getAssignedTo() != null) {
            throw new IllegalStateException("Ticket already assigned"); // will map to 409
        }
        User agent = userRepository.findById(agentId).orElseThrow();
        ticket.setAssignedTo(agent);
        ticket.setStatus(Ticket.Status.IN_PROGRESS);
        ticket.setUpdatedAt(Instant.now());
        return ticketRepository.save(ticket);
    }

    private void checkOwnership(Ticket ticket, String username) {
        User user = userRepository.findByUsername(username).orElseThrow();
        if (user.getRole() == User.Role.USER && !ticket.getCreatedBy().getUsername().equals(username)) {
            throw new AccessDeniedException("You can only access your own tickets");
        }
    }

    private Instant calculateSla(Ticket.Priority priority) {
        long hours = switch (priority) {
            case HIGH -> highHours;
            case MEDIUM -> mediumHours;
            case LOW -> lowHours;
        };
        return Instant.now().plus(hours, ChronoUnit.HOURS);
    }
}

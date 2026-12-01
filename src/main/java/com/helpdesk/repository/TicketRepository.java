package com.helpdesk.repository;

import com.helpdesk.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Query("SELECT DISTINCT t FROM Ticket t LEFT JOIN FETCH t.comments LEFT JOIN FETCH t.createdBy LEFT JOIN FETCH t.assignedTo WHERE t.createdBy.id = :userId")
    List<Ticket> findByCreatedByIdWithComments(@Param("userId") Long userId);

    @Query("SELECT DISTINCT t FROM Ticket t LEFT JOIN FETCH t.comments LEFT JOIN FETCH t.createdBy LEFT JOIN FETCH t.assignedTo")
    List<Ticket> findAllWithComments();

    @Query("SELECT DISTINCT t FROM Ticket t LEFT JOIN FETCH t.comments LEFT JOIN FETCH t.createdBy LEFT JOIN FETCH t.assignedTo WHERE t.id = :id")
    Optional<Ticket> findByIdWithComments(@Param("id") Long id);
}

package com.app.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.app.model.Request;

public interface RequestRepository extends JpaRepository<Request, Long> {
    List<Request> findByRecipientEmailIgnoreCase(String recipientEmail);
}

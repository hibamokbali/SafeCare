package com.safecare.Safecare_Back.repository;


import com.safecare.Safecare_Back.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, Long> {
}

package com.safecare.Safecare_Back.repository;


import com.safecare.Safecare_Back.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}

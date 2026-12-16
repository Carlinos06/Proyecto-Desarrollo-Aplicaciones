package com.corpaliv.auth.repository;

import com.corpaliv.auth.model.Role;
import com.corpaliv.auth.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    List<User> findAllByOrderByFechaCreacionDesc();

    long countByRolAndActivoTrue(Role rol);
}

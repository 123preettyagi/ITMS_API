package ITMS_API.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ITMS_API.entity.User;

public interface UserRepository extends JpaRepository<User, Long> 
{
    Optional<User> findByEmail(String email);
    Boolean existsByEmail(String email);
}
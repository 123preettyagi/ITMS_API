package ITMS_API.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ITMS_API.entity.Role;

public interface RoleRepository extends JpaRepository<Role, Long>
{
    Optional<Role> findByName(String name);
}
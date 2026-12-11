package ITMS_API.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import ITMS_API.entity.Temple;

public interface TempleRepository extends JpaRepository<Temple, Long> {
}

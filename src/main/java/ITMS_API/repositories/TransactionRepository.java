package ITMS_API.repositories;

import java.math.BigDecimal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ITMS_API.entity.TempleTransaction;
import ITMS_API.entity.TransactionType;

public interface TransactionRepository extends JpaRepository<TempleTransaction, Long> 
{

    @Query("select coalesce(sum(x.amount), 0) from TempleTransaction x where x.type = :type")
    BigDecimal sumByType(@Param("type") TransactionType type);
    
}
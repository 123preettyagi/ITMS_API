package ITMS_API.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ITMS_API.entity.Taluk;

public interface TalukRepository extends JpaRepository<Taluk, Long> 
{

    @Query("select k.name as name, count(t.id) as cnt "
         + "from Taluk k left join Temple t on t.taluk.id = k.id "
         + "where lower(k.district.name) = lower(:district) "
         + "group by k.id, k.name order by count(t.id) desc, k.name asc")
    List<NameCount> findTalukCountsByDistrict(@Param("district") String district);
}
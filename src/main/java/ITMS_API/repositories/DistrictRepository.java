package ITMS_API.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import ITMS_API.entity.District;

public interface DistrictRepository extends JpaRepository<District, Long> {

    boolean existsByNameIgnoreCase(String name);

    @Query("select d.name as name, count(t.id) as cnt "
         + "from District d left join Temple t on t.district.id = d.id "
         + "group by d.id, d.name order by count(t.id) desc, d.name asc")
    List<NameCount> findDistrictTempleCounts();
}
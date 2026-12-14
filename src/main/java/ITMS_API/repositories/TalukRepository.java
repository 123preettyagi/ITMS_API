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
    
    
    // NEW: taluks of ALL districts (or one district if :district is not null)
    /*
    @Query("select k.name as name, k.district.name as districtName, count(t.id) as cnt "
         + "from Taluk k left join Temple t on t.taluk.id = k.id "
         + "where (:district is null or lower(k.district.name) = lower(:district)) "
         + "group by k.id, k.name, k.district.name "
         + "order by count(t.id) desc, k.name asc")
    List<TalukCountRow> findTalukCounts(@Param("district") String district); */
    
    @Query("select k.name as name, k.district.name as districtName, count(t.id) as cnt "
    	     + "from Taluk k left join Temple t on t.taluk.id = k.id "
    	     + "where (cast(:district as string) is null "
    	     + "       or lower(k.district.name) = lower(cast(:district as string))) "
    	     + "group by k.id, k.name, k.district.name "
    	     + "order by count(t.id) desc, k.name asc")
    	List<TalukCountRow> findTalukCounts(@Param("district") String district);
    

    interface TalukCountRow {
        String getName();
        String getDistrictName();
        Long getCnt();
    }
}
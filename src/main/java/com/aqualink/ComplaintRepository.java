package com.aqualink;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface ComplaintRepository extends JpaRepository<Complaint,Long> {
List<Complaint> findByCitizenId(Long id);
List<Complaint> findByStaffId(Long id);
@Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select c from Complaint c where c.id=:id") Optional<Complaint> lockById(@Param("id") Long id);
}

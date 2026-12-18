
package com.dorm.dorm.repository;

import com.dorm.dorm.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByUniversityId(String universityId);

    boolean existsByUniversityIdAndIdNot(String universityId, Long id);

    List<Student> findByRoomId(Long roomId);

    long countByRoomId(Long roomId);
}

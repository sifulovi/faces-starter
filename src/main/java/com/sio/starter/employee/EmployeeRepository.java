package com.sio.starter.employee;

import java.util.Collection;
import java.util.Optional;

import jakarta.data.repository.BasicRepository;
import jakarta.data.repository.Param;
import jakarta.data.repository.Query;
import jakarta.data.repository.Repository;

@Repository
public interface EmployeeRepository extends BasicRepository<Employee, Long> {

    String MATCHES = """
            (lower(e.name) like :text or lower(e.email) like :text or lower(e.designation) like :text)
            and e.department in :departments and e.status in :statuses
            """;

    @Query("select count(e) from Employee e where " + MATCHES)
    long countMatches(@Param("text") String text, @Param("departments") Collection<Department> departments,
            @Param("statuses") Collection<EmployeeStatus> statuses);

    @Query("select e from Employee e where lower(e.email) = lower(:email)")
    Optional<Employee> findByEmailIgnoringCase(@Param("email") String email);
}

package com.sio.starter.employee;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import com.sio.starter.security.Permission;
import com.sio.starter.security.RequiresPermission;

@ApplicationScoped
@Transactional
public class EmployeeService {

    private static final Set<String> SORTABLE = Set.of("name", "department", "joiningDate", "salary", "status");

    @Inject
    private EmployeeRepository repository;
    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Written with EntityManager because GlassFish 8.0.5 creates invalid JPQL when a repository method sorts by two
     * fields, and without the second one (id) rows with equal values could repeat or go missing between pages.
     */
    @RequiresPermission(Permission.EMPLOYEE_VIEW)
    public List<Employee> find(EmployeeFilter filter, String sortField, boolean ascending, int first, int size) {
        String field = sortField != null && SORTABLE.contains(sortField) ? sortField : "name";
        return entityManager.createQuery("select e from Employee e where " + EmployeeRepository.MATCHES
                        + " order by e." + field + (ascending ? " asc" : " desc") + ", e.id", Employee.class)
                .setParameter("text", filter.textPattern())
                .setParameter("departments", filter.departments())
                .setParameter("statuses", filter.statuses())
                .setFirstResult(first)
                .setMaxResults(size)
                .getResultList();
    }

    @RequiresPermission(Permission.EMPLOYEE_VIEW)
    public int count(EmployeeFilter filter) {
        return (int) repository.countMatches(filter.textPattern(), filter.departments(), filter.statuses());
    }

    @RequiresPermission(Permission.EMPLOYEE_VIEW)
    public List<Employee> findAll() {
        return repository.findAll().toList();
    }

    @RequiresPermission(Permission.EMPLOYEE_VIEW)
    public Optional<Employee> findById(Long id) {
        return repository.findById(id);
    }

    @RequiresPermission(Permission.EMPLOYEE_EDIT)
    public boolean isEmailTaken(String email, Long exceptId) {
        return repository.findByEmailIgnoringCase(email).filter(e -> !e.getId().equals(exceptId)).isPresent();
    }

    @RequiresPermission(Permission.EMPLOYEE_EDIT)
    public void save(Employee employee) {
        repository.save(employee);
    }

    @RequiresPermission(Permission.EMPLOYEE_DELETE)
    public void delete(Long id) {
        repository.deleteById(id);
    }
}

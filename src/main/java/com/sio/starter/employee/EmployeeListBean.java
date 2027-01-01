package com.sio.starter.employee;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import org.primefaces.model.FilterMeta;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortMeta;

import com.sio.starter.i18n.Messages;

@Named("employeeList")
@ViewScoped
public class EmployeeListBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private EmployeeService service;
    @Inject
    private Messages messages;

    private EmployeeFilter filter = new EmployeeFilter();
    private LazyDataModel<Employee> employees;

    @PostConstruct
    void init() {
        employees = new EmployeeModel(service, filter);
    }

    public void clearFilter() {
        filter = new EmployeeFilter();
        employees = new EmployeeModel(service, filter);
    }

    public void delete(Employee employee) {
        service.delete(employee.getId());
        messages.info("employee.deleted", employee.getName());
    }

    public EmployeeFilter getFilter() { return filter; }
    public LazyDataModel<Employee> getEmployees() { return employees; }

    /** Loads one page at a time, so the table works the same with a database behind it. */
    private static class EmployeeModel extends LazyDataModel<Employee> {

        private static final long serialVersionUID = 1L;

        private final EmployeeService service;
        private final EmployeeFilter filter;

        EmployeeModel(EmployeeService service, EmployeeFilter filter) {
            this.service = service;
            this.filter = filter;
        }

        @Override
        public int count(Map<String, FilterMeta> filterBy) {
            return service.count(filter);
        }

        @Override
        public List<Employee> load(int first, int pageSize, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filterBy) {
            SortMeta sort = sortBy.values().stream().filter(SortMeta::isActive).findFirst().orElse(null);
            return service.find(filter, sort == null ? null : sort.getField(),
                    sort == null || sort.getOrder().isAscending(), first, pageSize);
        }
    }
}

package com.sio.starter.web;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;

import jakarta.inject.Inject;
import jakarta.inject.Named;

import org.omnifaces.cdi.ViewScoped;

import com.sio.starter.employee.Department;
import com.sio.starter.employee.Employee;
import com.sio.starter.employee.EmployeeStatus;
import com.sio.starter.i18n.Messages;

/** State of the component sample pages. */
@Named("samples")
@ViewScoped
public class SamplesBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private Messages messages;

    private final List<Employee> employees = exampleEmployees();
    private Employee selected;

    private String text;
    private String notes;
    private BigDecimal amount;
    private Integer quantity = 1;
    private LocalDate date;
    private Department department;
    private List<Department> departments;
    private EmployeeStatus status = EmployeeStatus.ACTIVE;
    private boolean agreed;
    private boolean enabled = true;

    public List<String> complete(String query) {
        String q = query.toLowerCase();
        return employees.stream().map(Employee::getName).filter(n -> n.toLowerCase().contains(q)).toList();
    }

    public void submit() {
        messages.info("samples.submitted");
    }

    public void notifyInfo() {
        messages.info("samples.infoText");
    }

    public void notifyError() {
        messages.error("samples.errorText");
    }

    private static List<Employee> exampleEmployees() {
        String[] names = {"Nusrat Jahan", "Tanvir Ahmed", "Farhana Akter", "Imran Hossain", "Sadia Islam", "Mahmudul Hasan",
            "Rumana Begum", "Arif Chowdhury", "Shirin Sultana", "Kamrul Islam", "Tasnim Rahman", "Habibur Rahman"};
        String[] designations = {"Software Engineer", "Accountant", "Sales Executive"};
        return IntStream.range(0, names.length).mapToObj(i -> {
            Employee e = new Employee();
            e.setId(i + 1L);
            e.setName(names[i]);
            e.setEmail(names[i].toLowerCase().replace(' ', '.') + "@example.com");
            e.setPhone("01700-%06d".formatted(100_000 + i * 7_919));
            e.setDepartment(Department.values()[i % Department.values().length]);
            e.setDesignation(designations[i % designations.length]);
            e.setJoiningDate(LocalDate.now().minusDays(20L + i * 31L));
            e.setSalary(BigDecimal.valueOf(32_000L + i * 7_300L));
            return e;
        }).toList();
    }

    public List<Employee> getEmployees() { return employees; }
    public long getBigNumber() { return 1_234_567; }
    public LocalDate getToday() { return LocalDate.now(); }
    public Employee getSelected() { return selected; }
    public void setSelected(Employee selected) { this.selected = selected; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }
    public List<Department> getDepartments() { return departments; }
    public void setDepartments(List<Department> departments) { this.departments = departments; }
    public EmployeeStatus getStatus() { return status; }
    public void setStatus(EmployeeStatus status) { this.status = status; }
    public boolean isAgreed() { return agreed; }
    public void setAgreed(boolean agreed) { this.agreed = agreed; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}

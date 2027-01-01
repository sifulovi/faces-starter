package com.sio.starter.web;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;

import com.sio.starter.employee.Department;
import com.sio.starter.employee.Employee;
import com.sio.starter.employee.EmployeeService;
import com.sio.starter.employee.EmployeeStatus;
import com.sio.starter.i18n.FormatBean;
import com.sio.starter.i18n.Messages;

@Named("dashboard")
@RequestScoped
public class DashboardBean {

    /** One bar of a chart and one row of the table below it. */
    public record Point(String label, long value) {
    }

    @Inject
    private EmployeeService service;
    @Inject
    private Messages messages;
    @Inject
    private FormatBean format;

    private List<Employee> staff = List.of();
    private List<Point> byDepartment = List.of();
    private List<Point> byYear = List.of();
    private List<Employee> newest = List.of();

    /** Called by the page for users who can view employees; the others get a page without figures. */
    public void load() {
        List<Employee> all = service.findAll();
        staff = all.stream().filter(e -> e.getStatus() != EmployeeStatus.INACTIVE).toList();
        byDepartment = Arrays.stream(Department.values())
                .map(d -> new Point(messages.get("department." + d),
                        staff.stream().filter(e -> e.getDepartment() == d).count()))
                .sorted(Comparator.comparingLong(Point::value).reversed())
                .toList();
        int thisYear = LocalDate.now().getYear();
        byYear = IntStream.rangeClosed(thisYear - 4, thisYear)
                .mapToObj(y -> new Point(format.year(y),
                        all.stream().filter(e -> e.getJoiningDate().getYear() == y).count()))
                .toList();
        newest = all.stream().sorted(Comparator.comparing(Employee::getJoiningDate).reversed()).limit(5).toList();
    }

    public int getHeadcount() {
        return staff.size();
    }

    public BigDecimal getMonthlyPayroll() {
        return staff.stream().map(Employee::getSalary).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long getOnLeave() {
        return staff.stream().filter(e -> e.getStatus() == EmployeeStatus.ON_LEAVE).count();
    }

    public long getJoinedLast90Days() {
        LocalDate from = LocalDate.now().minusDays(90);
        return staff.stream().filter(e -> e.getJoiningDate().isAfter(from)).count();
    }

    public String getDepartmentChart() {
        return barChart(byDepartment, messages.get("dashboard.employees"), "y");
    }

    public String getYearChart() {
        return barChart(byYear, messages.get("dashboard.newEmployees"), "x");
    }

    /** Only data: colors, fonts and number format come from resources/app/js/charts.js. */
    private static String barChart(List<Point> points, String label, String indexAxis) {
        JsonArrayBuilder labels = Json.createArrayBuilder();
        JsonArrayBuilder values = Json.createArrayBuilder();
        points.forEach(p -> {
            labels.add(p.label());
            values.add(p.value());
        });
        return Json.createObjectBuilder()
                .add("type", "bar")
                .add("data", Json.createObjectBuilder()
                        .add("labels", labels)
                        .add("datasets", Json.createArrayBuilder()
                                .add(Json.createObjectBuilder().add("label", label).add("data", values))))
                .add("options", Json.createObjectBuilder().add("indexAxis", indexAxis))
                .build().toString();
    }

    public List<Point> getByDepartment() { return byDepartment; }
    public List<Point> getByYear() { return byYear; }
    public List<Employee> getNewest() { return newest; }
}

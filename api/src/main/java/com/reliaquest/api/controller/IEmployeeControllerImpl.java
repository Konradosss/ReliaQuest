package com.reliaquest.api.controller;

import com.reliaquest.api.configuration.CacheConfig;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.request.EmployeeCreationRequest;
import com.reliaquest.api.service.EmployeeCreationService;
import com.reliaquest.api.service.EmployeeDeletionService;
import com.reliaquest.api.service.EmployeeFetcherService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class IEmployeeControllerImpl implements IEmployeeController<Employee, EmployeeCreationRequest> {

    private EmployeeFetcherService employeeFetcherService;
    private EmployeeCreationService employeeCreationService;
    private EmployeeDeletionService employeeDeletionService;
    private Logger logger = LoggerFactory.getLogger(IEmployeeControllerImpl.class);

    public IEmployeeControllerImpl(
            EmployeeFetcherService employeeFetcherService,
            EmployeeCreationService employeeCreationService,
            EmployeeDeletionService employeeDeletionService) {
        this.employeeFetcherService = employeeFetcherService;
        this.employeeCreationService = employeeCreationService;
        this.employeeDeletionService = employeeDeletionService;
    }

    @Override
    @Cacheable(CacheConfig.employeesCache)
    public ResponseEntity<List<Employee>> getAllEmployees() {
        var employees = employeeFetcherService.getAllEmployees();
        if (employees.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(employees);
    }

    @Override
    public ResponseEntity<List<Employee>> getEmployeesByNameSearch(String searchString) {
        var employees = employeeFetcherService.getEmployeesByNameSearch(searchString);
        if (employees.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(employees);
    }

    @Override
    public ResponseEntity<Employee> getEmployeeById(String id) {
        var employee = employeeFetcherService.getEmployeeById(id);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(employee);
    }

    @Override
    @Cacheable(CacheConfig.salaryCache)
    public ResponseEntity<Integer> getHighestSalaryOfEmployees() {
        var highest = employeeFetcherService.getHighestSalary();
        if (highest == 0) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(highest);
    }

    @Override
    @Cacheable(CacheConfig.topEmployeesCache)
    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames() {
        var employees = employeeFetcherService.getTopEarningEmployees();
        if (employees.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(employees);
    }

    @Override
    public ResponseEntity<Employee> createEmployee(@Validated @RequestBody EmployeeCreationRequest employeeInput) {
        var employee = employeeCreationService.createEmployee(employeeInput);
        return ResponseEntity.ok(employee);
    }

    @Override
    public ResponseEntity<String> deleteEmployeeById(@PathVariable String id) {
        var employeeName = employeeDeletionService.deleteEmployee(id);
        return ResponseEntity.ok(employeeName);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Object> handler(RuntimeException exception) {
        return ResponseEntity.internalServerError().body(exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handler(MethodArgumentNotValidException exception) {
        return ResponseEntity.internalServerError().body(exception.getMessage());
    }
}

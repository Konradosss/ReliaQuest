package com.reliaquest.api.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.reliaquest.api.cache.EmployeeCache;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.request.EmployeeCreationRequest;
import com.reliaquest.api.model.response.EmployeeResponse;
import java.net.URI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Service
public class EmployeeCreationService {

    private RestClient client;
    private EmployeeCache employeeCache;
    private ObjectMapper mapper;
    private Logger logger = LoggerFactory.getLogger(EmployeeCreationService.class);

    public EmployeeCreationService(RestClient client, EmployeeCache employeeCache, ObjectMapper mapper) {
        this.client = client;
        this.employeeCache = employeeCache;
        this.mapper = mapper;
    }

    public Employee createEmployee(EmployeeCreationRequest employeeCreationRequest) {
        validateEmployeeCreation(employeeCreationRequest.getName());

        var employee = callPostMethod(employeeCreationRequest);

        employeeCache.updateCache(employee);

        logger.info("Created employee: {}", employee.toString());

        return employee;
    }

    private Employee callPostMethod(EmployeeCreationRequest employeeCreationRequest) {
        try {
            var resp = client.post()
                    .uri(URI.create("http://localhost:8112/api/v1/employee"))
                    .body(employeeCreationRequest)
                    .retrieve()
                    .toEntity(String.class);

            var employee = mapper.readValue(resp.getBody(), EmployeeResponse.class);
            return employee.getData();
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        } catch (HttpClientErrorException e) {
            logger.error("Post Call to Employee API failed", e);
            throw new RuntimeException("Post Call to Employee API failed: " + e);
        }
    }

    private void validateEmployeeCreation(String employeeName) {
        // only allow one employee with a given name
        var existingEmployees = employeeCache.getCache().values().stream()
                .filter(employee -> employee.getName().equals(employeeName))
                .toList();

        if (!existingEmployees.isEmpty()) {
            logger.error(
                    "Employee with name: {} already exists",
                    existingEmployees.get(0).getName());
            throw new RuntimeException(
                    "Employee with name: " + existingEmployees.get(0).getName() + " already exists");
        }
    }
}

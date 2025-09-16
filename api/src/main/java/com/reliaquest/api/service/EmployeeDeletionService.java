package com.reliaquest.api.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.reliaquest.api.cache.EmployeeCache;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.request.EmployeeDeletionRequest;
import com.reliaquest.api.model.response.EmployeeResponse;
import java.net.URI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Service
public class EmployeeDeletionService {

    private RestClient client;
    private EmployeeCache employeeCache;
    private ObjectMapper mapper;
    private Logger logger = LoggerFactory.getLogger(EmployeeDeletionService.class);

    public EmployeeDeletionService(RestClient client, EmployeeCache employeeCache, ObjectMapper mapper) {
        this.client = client;
        this.employeeCache = employeeCache;
        this.mapper = mapper;
    }

    public String deleteEmployee(String id) {
        var employee = fetchEmployeeFromCacheOrAPI(id);

        callDeleteMethod(employee.getName());

        employeeCache.removeFromCache(employee);

        logger.info("Removed employee: {}", employee);

        return employee.getName();
    }

    private Employee fetchEmployeeFromCacheOrAPI(String id) {
        var employee = employeeCache.getCache().get(id);

        if (employee == null) {
            logger.info("Employee: {} not found in cache, falling back to Employee API", id);
            employee = fetchEmployeeFromAPI(id);
        }
        return employee;
    }

    private void callDeleteMethod(String employeeName) {
        try {
            client.method(HttpMethod.DELETE)
                    .uri(URI.create("http://localhost:8112/api/v1/employee"))
                    .body(new EmployeeDeletionRequest(employeeName))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException e) {
            logger.error("Delete Call to Employee API failed", e);
            throw new RuntimeException("Delete Call to Employee API failed: " + e);
        }
    }

    private Employee fetchEmployeeFromAPI(String id) {
        try {
            var employeeResp = client.get()
                    .uri(URI.create("http://localhost:8112/api/v1/employee/" + id))
                    .retrieve()
                    .toEntity(String.class);

            return mapper.readValue(employeeResp.getBody(), EmployeeResponse.class)
                    .getData();
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        } catch (HttpClientErrorException e) {
            logger.error("Employee with id: {} not found", id);
            throw new RuntimeException("Employee with id: " + id + " not found");
        }
    }
}

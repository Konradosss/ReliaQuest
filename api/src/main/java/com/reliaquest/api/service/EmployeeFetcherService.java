package com.reliaquest.api.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reliaquest.api.cache.EmployeeCache;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.response.EmployeeListResponse;
import java.net.URI;
import java.util.Comparator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Service
public class EmployeeFetcherService {

    private RestClient client;
    private EmployeeCache employeeCache;
    private ObjectMapper mapper;
    private Logger logger = LoggerFactory.getLogger(EmployeeFetcherService.class);

    public EmployeeFetcherService(RestClient client, EmployeeCache employeeCache, ObjectMapper mapper) {
        this.client = client;
        this.employeeCache = employeeCache;
        this.mapper = mapper;
    }

    public List<Employee> getAllEmployees() {
        return employeeCache.getCache().values().stream().toList();
    }

    public Employee getEmployeeById(String id) {
        return employeeCache.getCache().get(id);
    }

    public List<Employee> getEmployeesByNameSearch(String nameToMatch) {
        return employeeCache.getCache().values().stream()
                .filter(employee -> employee.getName().contains(nameToMatch))
                .toList();
    }

    public List<String> getTopEarningEmployees() {
        return employeeCache.getCache().values().stream()
                .sorted(Comparator.comparing(Employee::getSalary).reversed())
                .limit(10)
                .map(Employee::getName)
                .toList();
    }

    public Integer getHighestSalary() {
        var highestSalary = employeeCache.getCache().values().stream()
                .sorted(Comparator.comparing(Employee::getSalary).reversed())
                .limit(1)
                .map(Employee::getSalary)
                .findFirst();

        return highestSalary.orElse(0);
    }

    @Scheduled(fixedRate = 30_000) // poll every 30 seconds
    public void updateCache() {
        var response = this.fetchEmployeeListFromAPI();
        if (response != null) {
            logger.info("Populating cache");
            employeeCache.replaceCache(response.getData());
        }
    }

    private EmployeeListResponse fetchEmployeeListFromAPI() {
        EmployeeListResponse response = null;
        try {
            response = fetchData();
        } catch (HttpClientErrorException e) {
            logger.warn("Get Call to Employee API failed", e);
        }
        return response;
    }

    private EmployeeListResponse fetchData() {
        return client.get()
                .uri(URI.create("http://localhost:8112/api/v1/employee"))
                .retrieve()
                .body(EmployeeListResponse.class);
    }
}

package com.reliaquest.api.cache;

import com.reliaquest.api.configuration.CacheConfig;
import com.reliaquest.api.model.Employee;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

@Service
public class EmployeeCache {

    private ConcurrentHashMap<String, Employee> cache = new ConcurrentHashMap<>();

    public ConcurrentHashMap<String, Employee> getCache() {
        return cache;
    }

    @CacheEvict(
            value = {CacheConfig.employeesCache, CacheConfig.salaryCache, CacheConfig.topEmployeesCache},
            allEntries = true)
    public void updateCache(Employee employee) {
        cache.put(employee.getId(), employee);
    }

    @CacheEvict(
            value = {CacheConfig.employeesCache, CacheConfig.salaryCache, CacheConfig.topEmployeesCache},
            allEntries = true)
    public void replaceCache(List<Employee> employeeList) {
        var newCache = new ConcurrentHashMap<String, Employee>();
        for (Employee employee : employeeList) {
            newCache.put(employee.getId(), employee);
        }
        cache = newCache;
    }

    @CacheEvict(
            value = {CacheConfig.employeesCache, CacheConfig.salaryCache, CacheConfig.topEmployeesCache},
            allEntries = true)
    public void removeFromCache(Employee employee) {
        cache.remove(employee.getId());
    }
}

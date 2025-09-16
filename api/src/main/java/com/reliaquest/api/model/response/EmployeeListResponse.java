package com.reliaquest.api.model.response;

import com.reliaquest.api.model.Employee;
import java.util.List;

public class EmployeeListResponse {

    private List<Employee> data;
    private String status;

    public EmployeeListResponse(List<Employee> data, String status) {
        this.data = data;
        this.status = status;
    }

    public EmployeeListResponse() {}

    public List<Employee> getData() {
        return data;
    }

    public void setData(List<Employee> data) {
        this.data = data;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

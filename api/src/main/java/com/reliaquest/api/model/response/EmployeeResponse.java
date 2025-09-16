package com.reliaquest.api.model.response;

import com.reliaquest.api.model.Employee;

public class EmployeeResponse {

    private Employee data;
    private String status;

    public EmployeeResponse(Employee data, String status) {
        this.data = data;
        this.status = status;
    }

    public EmployeeResponse(String status) {
        this.status = status;
    }

    public EmployeeResponse() {}

    public Employee getData() {
        return data;
    }

    public void setData(Employee data) {
        this.data = data;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

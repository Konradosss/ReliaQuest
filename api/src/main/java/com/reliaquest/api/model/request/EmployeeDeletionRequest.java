package com.reliaquest.api.model.request;

public class EmployeeDeletionRequest {

    private String name;

    public EmployeeDeletionRequest(String name) {
        this.name = name;
    }

    public EmployeeDeletionRequest() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

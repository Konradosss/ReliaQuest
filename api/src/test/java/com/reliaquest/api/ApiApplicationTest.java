package com.reliaquest.api;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.request.EmployeeCreationRequest;
import com.reliaquest.api.model.response.EmployeeListResponse;
import com.reliaquest.api.model.response.EmployeeResponse;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
class ApiApplicationTest {

    private static WireMockServer mockServer = new WireMockServer(8112);
    private static ObjectMapper mapper = new ObjectMapper();
    private static File employeeListFile = new File(ApiApplicationTest.class
            .getClassLoader()
            .getResource("__files/200/allEmployees.json")
            .getFile());
    private static File employeeCreationFile = new File(ApiApplicationTest.class
            .getClassLoader()
            .getResource("__files/200/employeeCreation.json")
            .getFile());

    private RestClient restClient = RestClient.create();
    private EmployeeListResponse expectedEmployeeList = mapper.readValue(employeeListFile, EmployeeListResponse.class);

    ApiApplicationTest() throws IOException {}

    @BeforeAll
    static void before() throws IOException {
        var employeeList = mapper.readValue(employeeListFile, EmployeeListResponse.class);

        mockServer.start();

        mockServer.stubFor(get("/api/v1/employee")
                .willReturn(aResponse()
                        .withBody(mapper.writeValueAsString(employeeList))
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")));
    }

    @Test
    @DirtiesContext
    void getAllEmployeesShouldReturnCorrectResult() throws IOException {
        var resp = restClient
                .get()
                .uri(URI.create("http://localhost:8111/"))
                .retrieve()
                .toEntity(String.class);

        var employeeList = mapper.readValue(resp.getBody(), new TypeReference<List<Employee>>() {});

        assertEquals(50, employeeList.size());
        for (Employee employee : employeeList) {
            assertTrue(expectedEmployeeList.getData().stream()
                    .anyMatch(employeeToMatch -> employeeToMatch.toString().equals(employee.toString())));
        }
    }

    @Test
    @DirtiesContext
    void getEmployeeShouldReturnCorrectResult() throws IOException {
        var resp = restClient
                .get()
                .uri(URI.create("http://localhost:8111/4c200d8f-d600-4f5f-b143-28e21ccb07d5"))
                .retrieve()
                .toEntity(String.class);

        var employee = mapper.readValue(resp.getBody(), Employee.class);

        assertEquals("Jospeh Schmeler", employee.getName());
        assertEquals(316926, employee.getSalary());
        assertEquals(16, employee.getAge());
        assertEquals("Education Orchestrator", employee.getTitle());
        assertEquals("teejay_thompson@company.com", employee.getEmail());
    }

    @Test
    @DirtiesContext
    void searchEmployeeReturnsCorrectResult() throws IOException {
        var searchString = "ton";
        var resp = restClient
                .get()
                .uri(URI.create("http://localhost:8111/search/" + searchString))
                .retrieve()
                .toEntity(String.class);

        var employeeList = mapper.readValue(resp.getBody(), new TypeReference<List<Employee>>() {});

        assertEquals(2, employeeList.size());
        assertTrue(employeeList.stream()
                .anyMatch(employeeToMatch -> employeeToMatch.getName().equals("Bryon Johnston")));
        assertTrue(employeeList.stream()
                .anyMatch(employeeToMatch -> employeeToMatch.getName().equals("Trenton Boyle")));
    }

    @Test
    @DirtiesContext
    void getHighestSalaryReturnsCorrectResult() {
        var resp = restClient
                .get()
                .uri(URI.create("http://localhost:8111/highestSalary"))
                .retrieve()
                .toEntity(String.class);

        assertEquals("458336", resp.getBody());
    }

    @Test
    @DirtiesContext
    void getTopTenEmployees() throws IOException {
        var resp = restClient
                .get()
                .uri(URI.create("http://localhost:8111/topTenHighestEarningEmployeeNames"))
                .retrieve()
                .toEntity(String.class);

        var employeeNameList = mapper.readValue(resp.getBody(), new TypeReference<List<String>>() {});
        System.out.println(employeeNameList);
        var expectedList = List.of(
                "Hyman Altenwerth",
                "Lincoln Dach",
                "Arlene Beier",
                "Mr. Elden Glover",
                "Donnie Turner",
                "Luigi Fisher",
                "Golden Reinger",
                "Jefferey Runolfsson",
                "Leigh Homenick",
                "Debi Kuhlman");
        for (String name : employeeNameList) {
            assertTrue(expectedList.contains(name));
        }
    }

    @Test
    @DirtiesContext
    void createEmployeeReturnsCorrectResult() throws IOException {

        var name = "Papaj";
        var salary = 2137;
        var age = 22;
        var title = "Professional Computer Toucher";

        var employeeRequest = new EmployeeCreationRequest(name, salary, age, title);

        mockServer.stubFor(post("/api/v1/employee")
                .willReturn(aResponse()
                        .withBody(mapper.writeValueAsString(
                                mapper.readValue(employeeCreationFile, EmployeeResponse.class)))
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")));

        var respCreate = restClient
                .post()
                .uri(URI.create("http://localhost:8111/"))
                .body(mapper.writeValueAsString(employeeRequest))
                .header("Content-Type", "application/json")
                .retrieve()
                .toEntity(String.class);

        var respListAll = restClient
                .get()
                .uri(URI.create("http://localhost:8111/"))
                .retrieve()
                .toEntity(String.class);

        var employeeList = mapper.readValue(respListAll.getBody(), new TypeReference<List<Employee>>() {});

        var returnedEmployee = mapper.readValue(respCreate.getBody(), Employee.class);

        assertEquals(51, employeeList.size());

        assertTrue(respCreate.getStatusCode().is2xxSuccessful());
        assertEquals(age, returnedEmployee.getAge());
        assertEquals(salary, returnedEmployee.getSalary());
        assertEquals(name, returnedEmployee.getName());
        assertEquals(title, returnedEmployee.getTitle());
    }

    @Test
    @DirtiesContext
    void deleteEmployeeReturnsCorrectResult() throws IOException {
        var name = "Brooks Boyer";
        var id = "2e910593-68b2-4b5d-9632-b532c7dd1bc8";

        mockServer.stubFor(delete("/api/v1/employee")
                .willReturn(aResponse()
                        .withBody(
                                """
                                        {
                                          "data": true,
                                          "status": "Successfully processed request."
                                        }
                                        """)
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")));

        var respDelete = restClient
                .delete()
                .uri(URI.create("http://localhost:8111/" + id))
                .retrieve()
                .toEntity(String.class);

        var nameResponse = respDelete.getBody();

        assertEquals(name, nameResponse.toString());
    }

    @Test
    @DirtiesContext
    void createEmployeeWithExistingNameFails() throws IOException {

        var name = "Brooks Boyer";
        var salary = 111111;
        var age = 25;
        var title = "Professional Computer Toucher";

        var employeeRequest = new EmployeeCreationRequest(name, salary, age, title);

        var exception = assertThrows(HttpServerErrorException.class, () -> {
            restClient
                    .post()
                    .uri(URI.create("http://localhost:8111/"))
                    .body(mapper.writeValueAsString(employeeRequest))
                    .header("Content-Type", "application/json")
                    .retrieve()
                    .toEntity(String.class);
        });

        assertTrue(exception.getMessage().contains("Employee with name: " + name + " already exists"));
    }

    /**
     * I could add many more tests here alas, this margin is too narrow to contain them
     * (and I don't have that much time :( )
     */
}

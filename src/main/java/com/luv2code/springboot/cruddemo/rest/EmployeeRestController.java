package com.luv2code.springboot.cruddemo.rest;

import com.luv2code.springboot.cruddemo.entity.Employee;
import com.luv2code.springboot.cruddemo.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")

public class EmployeeRestController {
    private EmployeeService employeeService;
    private JsonMapper jsonMapper ;

    // quick and dirty: inject employee dao (use constructor injection)
    @Autowired
    public EmployeeRestController(EmployeeService employeeService , JsonMapper jsonMapper)
    {
          this.employeeService = employeeService;
          this.jsonMapper = jsonMapper;
    }

    // expose "/employees" and return a list of employees

    @GetMapping("/employees")
    public List<Employee> findAll()
    {
        return employeeService.findAll();
    }

    // add mapping for get employees/{employeeId}

    @GetMapping("/employees/{employeeId}")
    public Employee findById(@PathVariable int employeeId)
    {
        Employee employee = employeeService.findById(employeeId);
        if(employee==null)
        {
         throw new RuntimeException("Employee not found:- "+employeeId);
        }
        return employee;

    }

    // add mapping for post "/employees" - add new employee
    @PostMapping("/employees")
    public Employee addEmployee(@RequestBody Employee employee)
    {
        // also just in case they pass an id in json ...  set id to 0
        // this is to force a save for new item .... instead of update
        employee.setId(0);
        Employee dbEmployee = employeeService.save(employee);
        return dbEmployee;
    }

    // add mapping for PUT /employees .... update an existing employee

    @PutMapping("/employees")
    public Employee updateEmployee(@RequestBody Employee employee)
    {
        Employee dbEmployee = employeeService.save(employee);
    return dbEmployee;
    }
//    @DeleteMapping("/employees/{employeeId}")
//    public void deleteEmployee(@PathVariable int employeeId)
//    {
//         employeeService.deleteById(employeeId);
//    }

    // add mapping for patch

    @PatchMapping("/employees/{employeeId}")
    public Employee patchEmployee(@PathVariable int employeeId,
                                  @RequestBody Map<String, Object> patchPayLoad){

        Employee employee = employeeService.findById(employeeId);

        // throw exception if null

        if(employee==null)
        {
            throw new RuntimeException("Employee not found:- "+employeeId);
        }

        // throw exception if request body has id key
        if(patchPayLoad.containsKey("id")){
            throw new RuntimeException("employee id not allowed in request body - "+employee);
        }

        Employee patchedEmployee = jsonMapper.updateValue(employee, patchPayLoad);

        Employee dbEmployee = employeeService.save(patchedEmployee);

        return dbEmployee;
    }

    // add mapping for delete /employees/{employeeId} - delete employee

    @DeleteMapping("/employees/{employeeId}")
    public String deleleteEmployee(@PathVariable int employeeId)
    {
        Employee employee = employeeService.findById(employeeId);
        // throw exception if null
        if(employee==null){
            throw new RuntimeException("Employee not found:- "+employeeId);
        }

        employeeService.deleteById(employeeId);

        return "deleted employee id -: "+employeeId;
    }






}

package com.rwanda.erp.employment;

import com.rwanda.erp.common.ApiException;
import com.rwanda.erp.employee.Employee;
import com.rwanda.erp.employee.EmployeeRepository;
import com.rwanda.erp.employment.dto.EmploymentRequest;
import com.rwanda.erp.employment.dto.EmploymentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmploymentService {

    private final EmploymentRepository employmentRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional
    public EmploymentResponse create(EmploymentRequest request) {
        if (employmentRepository.findByCode(request.getCode()).isPresent()) {
            throw new ApiException("Employment code already exists: " + request.getCode());
        }

        Employee employee = employeeRepository.findByCode(request.getEmployeeCode())
                .orElseThrow(() -> new ApiException("Employee not found: " + request.getEmployeeCode()));

        Employment employment = Employment.builder()
                .code(request.getCode())
                .employee(employee)
                .department(request.getDepartment())
                .position(request.getPosition())
                .baseSalary(request.getBaseSalary())
                .status(request.getStatus())
                .joiningDate(request.getJoiningDate())
                .build();

        return toResponse(employmentRepository.save(employment));
    }

    @Transactional(readOnly = true)
    public List<EmploymentResponse> findAll() {
        return employmentRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EmploymentResponse findByCode(String code) {
        return employmentRepository.findByCode(code)
                .map(this::toResponse)
                .orElseThrow(() -> new ApiException("Employment not found: " + code));
    }

    @Transactional
    public EmploymentResponse update(String code, EmploymentRequest request) {
        Employment employment = employmentRepository.findByCode(code)
                .orElseThrow(() -> new ApiException("Employment not found: " + code));

        Employee employee = employeeRepository.findByCode(request.getEmployeeCode())
                .orElseThrow(() -> new ApiException("Employee not found: " + request.getEmployeeCode()));

        employment.setEmployee(employee);
        employment.setDepartment(request.getDepartment());
        employment.setPosition(request.getPosition());
        employment.setBaseSalary(request.getBaseSalary());
        employment.setStatus(request.getStatus());
        employment.setJoiningDate(request.getJoiningDate());

        return toResponse(employmentRepository.save(employment));
    }

    @Transactional
    public void delete(String code) {
        Employment employment = employmentRepository.findByCode(code)
                .orElseThrow(() -> new ApiException("Employment not found: " + code));
        employmentRepository.delete(employment);
    }

    private EmploymentResponse toResponse(Employment employment) {
        Employee employee = employment.getEmployee();
        return EmploymentResponse.builder()
                .id(employment.getId())
                .code(employment.getCode())
                .employeeCode(employee.getCode())
                .employeeName(employee.getFirstName() + " " + employee.getLastName())
                .department(employment.getDepartment())
                .position(employment.getPosition())
                .baseSalary(employment.getBaseSalary())
                .status(employment.getStatus())
                .joiningDate(employment.getJoiningDate())
                .build();
    }
}

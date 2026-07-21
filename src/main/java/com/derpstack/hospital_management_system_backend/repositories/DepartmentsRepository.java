package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Departments;
import com.derpstack.hospital_management_system_backend.enums.DeptType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DepartmentsRepository extends JpaRepository<Departments, Integer> {
    Page<Departments> findDepartmentsByDeptTypeAndOwner(DeptType deptType, Companies company, Pageable pageable);
    Optional<Departments> findDepartmentsByOwner(Companies company);
    Page<Departments> findDepartmentsByDeptTypeAndOwnerAndActive(DeptType deptType, Companies company, Boolean active, Pageable pageable);
}

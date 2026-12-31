
package bankmanagement.model;

import java.time.LocalDate;

/**
 * Staff model class.
 * Represents employee information stored in the staff table.
 * Login information is maintained separately in the User class.
 */
public class Staff {

    // Unique staff ID generated automatically by the database
    private Long staffId;

    // Connects this staff record to the users table
    private Long userId;

    // Unique employee identification number
    private String employeeNumber;

    // Department where the employee works
    private String department;

    // Employee's job position
    private String jobTitle;

    // Employment status: ACTIVE or INACTIVE
    private String employmentStatus;

    // Date the employee was hired
    private LocalDate hiredAt;


    // 1. Default constructor
    public Staff() {
    }


    // 2. Constructor for creating a new staff record
    public Staff(Long userId,
                 String employeeNumber,
                 String department,
                 String jobTitle,
                 String employmentStatus,
                 LocalDate hiredAt) {

        this.userId = userId;
        this.employeeNumber = employeeNumber;
        this.department = department;
        this.jobTitle = jobTitle;
        this.employmentStatus = employmentStatus;
        this.hiredAt = hiredAt;
    }


    // 3. Constructor for retrieving an existing staff record
    public Staff(Long staffId,
                 Long userId,
                 String employeeNumber,
                 String department,
                 String jobTitle,
                 String employmentStatus,
                 LocalDate hiredAt) {

        this.staffId = staffId;
        this.userId = userId;
        this.employeeNumber = employeeNumber;
        this.department = department;
        this.jobTitle = jobTitle;
        this.employmentStatus = employmentStatus;
        this.hiredAt = hiredAt;
    }


    // 4. Getter and setter methods

    public Long getStaffId() {
        return staffId;
    }

    public void setStaffId(Long staffId) {
        this.staffId = staffId;
    }


    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }


    public String getEmployeeNumber() {
        return employeeNumber;
    }

    public void setEmployeeNumber(String employeeNumber) {
        this.employeeNumber = employeeNumber;
    }


    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }


    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }


    public String getEmploymentStatus() {
        return employmentStatus;
    }

    public void setEmploymentStatus(String employmentStatus) {
        this.employmentStatus = employmentStatus;
    }


    public LocalDate getHiredAt() {
        return hiredAt;
    }

    public void setHiredAt(LocalDate hiredAt) {
        this.hiredAt = hiredAt;
    }


    // 5. Returns readable staff information
    @Override
    public String toString() {

        return "Staff{" +
                "staffId=" + staffId +
                ", userId=" + userId +
                ", employeeNumber='" + employeeNumber + '\'' +
                ", department='" + department + '\'' +
                ", jobTitle='" + jobTitle + '\'' +
                ", employmentStatus='" + employmentStatus + '\'' +
                ", hiredAt=" + hiredAt +
                '}';
    }
}



package com.example.demo.dto;

import jakarta.validation.constraints.*;

public class StudentRequestDTO {

    @NotBlank(message = "Name should not be blank")
    private String name;

    @Min(value = 18, message = "Age must be 18 or above")
    private int age;

    @NotBlank(message = "City should not be blank")
    private String city;

    @Email(message = "Please enter a valid email")
    @NotBlank(message = "Email should not be blank")
    private String email;

    private Long phone;

    // Getters
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getCity() { return city; }
    public String getEmail() { return email; }
    public Long getPhone() { return phone; }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setAge(int age) { this.age = age; }
    public void setCity(String city) { this.city = city; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(Long phone) { this.phone = phone; }
}
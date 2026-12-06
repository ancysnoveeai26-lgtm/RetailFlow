package com.college.ecommerce.dto;
import jakarta.validation.constraints.NotBlank;
public record StatusRequest(@NotBlank String status) {}

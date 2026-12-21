package com.equiprent.user;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown=true)
public record ProfileUpdateRequest(@Size(min=1,max=100) String name,
    @Pattern(regexp="^$|^\\+[1-9][0-9]{7,14}$",message="Enter a valid international phone number.") String phone,
    @Size(max=500) String bio,@Size(max=100) String city,@Size(max=100) String locality) {}

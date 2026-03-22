package com.example.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ErrorBody {

    private String detail;

    public static ErrorBody of(String detail) {
        return new ErrorBody(detail);
    }
}

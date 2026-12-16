package com.smartbudget.dto.common;

public record ErrorResponse (
        Integer status,
        String message
){

}

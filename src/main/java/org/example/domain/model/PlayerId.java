package org.example.domain.model;

public record PlayerId(String value) {
    @Override
    public String toString() { return value; }
}
package com.redcollar.gateway.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DemoResult {
    private String label;
    private double confidence;
}
// This class represents the result of a demo task, containing a label and its confidence score.
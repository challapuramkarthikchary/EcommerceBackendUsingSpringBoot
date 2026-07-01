package com.ecommerce.SpringBootProject.Exceptions;

public class ResourceNotFoundException  extends RuntimeException{
    public String resourceName;
    public String field;
    public String fieldname;
    public Long fieldId;

    public ResourceNotFoundException() {
    }

    public ResourceNotFoundException(String resourceName, String field, String fieldname) {
        super(String.format("%s not found with %s : %s", resourceName, field, fieldname));
        this.resourceName = resourceName;
        this.field = field;
        this.fieldname = fieldname;
    }

    public ResourceNotFoundException(String resourceName, String field, Long fieldId) {
        super(String.format("%s not found with %s: %d",resourceName,field,fieldId));
        this.resourceName = resourceName;
        this.field = field;
        this.fieldId = fieldId;
    }
}

package oopProject.models.users;

import oopProject.exceptions.SystemException;
import oopProject.utils.Validator;

import java.io.Serial;


public abstract class Employee extends User {

    @Serial
    private static final long serialVersionUID = 1L;

    protected String position;      // e.g. "Junior Technician", "System Administrator"
    protected String department;    // e.g. "IT Infrastructure", "Finance"

    protected Employee(String id,
                       String firstName,
                       String lastName,
                       String email,
                       String password,
                       String position,
                       String department) {
        super(id, firstName, lastName, email, password);
        if (!Validator.isNotBlank(position)) {
            throw new SystemException("Position must not be blank", "ERR_BLANK_POSITION");
        }
        if (!Validator.isNotBlank(department)) {
            throw new SystemException("Department must not be blank", "ERR_BLANK_DEPARTMENT");
        }
        this.position   = position;
        this.department = department;
    }

    public String getPosition()   { return position; }
    public String getDepartment() { return department; }

    public void setPosition(String position) {
        if (!Validator.isNotBlank(position))
            throw new SystemException("Position must not be blank", "ERR_BLANK_POSITION");
        this.position = position;
    }
}

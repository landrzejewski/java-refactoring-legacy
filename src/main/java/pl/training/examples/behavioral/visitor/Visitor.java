package pl.training.examples.behavioral.visitor;

import pl.training.examples.behavioral.visitor.Department;
import pl.training.examples.behavioral.visitor.Employee;
import pl.training.examples.behavioral.visitor.SuperDepartment;

public interface Visitor {

    default  void visit(Department department) {
    }

    default  void visit(SuperDepartment department) {
    }

    default void visit(Employee employee) {
    }

}

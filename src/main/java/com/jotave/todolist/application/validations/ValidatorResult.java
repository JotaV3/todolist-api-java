package com.jotave.todolist.application.validations;

import java.util.ArrayList;
import java.util.List;

public record ValidatorResult(List<InvalidField> invalidFieldList) {

    public static ValidatorResult newValidationResult() {
        return new ValidatorResult(new ArrayList<>());
    }

    public void addInvalidFieldToList(InvalidField invalidField) {
        invalidFieldList.add(invalidField);
    }

    public boolean isInvalid() {
        return !invalidFieldList.isEmpty();
    }
}

package ru.stepchenkov._util.validate.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ru.stepchenkov._util.validate.AmountSearchConsistent;
import ru.stepchenkov.entity.operations.OperationSearchRq;

public class AmountSearchTypeValidator implements ConstraintValidator<AmountSearchConsistent, OperationSearchRq> {
    @Override
    public boolean isValid(OperationSearchRq request, ConstraintValidatorContext context) {
        boolean amountPresent = request.getAmount() != null;
        boolean typePresent = request.getAmountSearchType() != null;

        if (amountPresent == typePresent) return true;
        context.disableDefaultConstraintViolation();

        if (amountPresent) {
            context.buildConstraintViolationWithTemplate(
                            "amountSearchType is required if amount is specified")
                    .addPropertyNode("amountSearchType")
                    .addConstraintViolation();
        } else {
            context.buildConstraintViolationWithTemplate(
                            "amount is required if amountSearchType is specified")
                    .addPropertyNode("amount")
                    .addConstraintViolation();
        }

        return false;
    }
}

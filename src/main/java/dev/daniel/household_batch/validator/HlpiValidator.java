package dev.daniel.household_batch.validator;

import dev.daniel.household_batch.entity.Hlpi;
import dev.daniel.household_batch.interfaces.Validator;

import static dev.daniel.household_batch.utility.ValidatorHelper.*;

public class HlpiValidator implements Validator {
    @Override
    public void validate(Hlpi hlpi) {
        notEmpty(hlpi.name(), "name");
        notEmpty(hlpi.seriesRef(), "seriesRef");
        notEmpty(hlpi.quarter(), "quarter");
        notEmpty(hlpi.type(), "type");
        notEmpty(hlpi.nzhec(), "nzhec");
        notEmpty(hlpi.nzhecName(), "nzhecName");
        notEmpty(hlpi.nzhecShort(), "nzhecShort");
        notEmpty(hlpi.level(), "level");
        notEmpty(hlpi.index(), "index");
        notEmpty(hlpi.changeQ(), "changeQ");
        notEmpty(hlpi.changeA(), "changeA");

        requireDouble(hlpi.index(), "index");
        requireDecimalOrNA(hlpi.changeQ(), "changeQ");
        requireDecimalOrNA(hlpi.changeA(), "changeA");
    }


}

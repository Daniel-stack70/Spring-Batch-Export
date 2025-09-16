package dev.daniel.household_batch.processor;

import dev.daniel.household_batch.entity.Hlpi;
import dev.daniel.household_batch.validator.HlpiValidator;
import org.springframework.batch.item.ItemProcessor;

public class HlpiProcessor implements ItemProcessor<Hlpi, Hlpi> {

    private final HlpiValidator validator = new HlpiValidator();

    @Override
    public Hlpi process(final Hlpi hlpi) {
        System.out.println("Processing: " + hlpi);
        validator.validate(hlpi);
        return hlpi;
    }

}

package com.yumatic.backend.infrastructure.primary.validation;

import jakarta.validation.GroupSequence;

public class ValidationSequences {

    public interface BasicValidation {}
    public interface SizeValidation {}
    public interface FormatValidation {}
    public interface PatternValidation {}

    @GroupSequence({
            BasicValidation.class,
            SizeValidation.class,
            FormatValidation.class,
            PatternValidation.class
    })
    public interface Complete {}

}

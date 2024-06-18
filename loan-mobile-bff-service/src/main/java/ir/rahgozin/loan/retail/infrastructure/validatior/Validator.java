package ir.rahgozin.loan.retail.infrastructure.validatior;


import java.lang.annotation.*;
import java.util.regex.Pattern;

@Repeatable(Validators.class)
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Validator {
    String name();

    ValidationType regex() default ValidationType.NONE;

    double min() default Double.MIN_VALUE;

    double max() default Double.MIN_VALUE;

    boolean notEmpty() default false;

    enum ValidationType {
        DIGIT_AND_LETTER, LETTER, DIGIT, NONE;
        private static final Pattern DIGIT_AND_LETTER_ALLOWED = Pattern.compile("^[a-zA-Z0-9_. ]*$");
        private static final Pattern DIGIT_ALLOWED = Pattern.compile("^[0-9.]*$");
        private static final Pattern LETTER_ALLOWED = Pattern.compile("^[a-zA-Z_.-]*$");


        public Pattern pattern() {
            return switch (this) {
                case DIGIT_AND_LETTER -> DIGIT_AND_LETTER_ALLOWED;
                case LETTER -> LETTER_ALLOWED;
                case DIGIT -> DIGIT_ALLOWED;
                case NONE -> null;
            };
        }
    }
}

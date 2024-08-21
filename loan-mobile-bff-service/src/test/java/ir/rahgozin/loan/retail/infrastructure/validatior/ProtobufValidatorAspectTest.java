package ir.rahgozin.loan.retail.infrastructure.validatior;

import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.bluebank.LoanApplicationInitiateQuery;
import solutions.saman.bluebank.services.LoanInitiateApplicationRequest;

import java.lang.annotation.Annotation;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@SpringJUnitConfig({
        ProtobufValidatorAspect.class
})
class ProtobufValidatorAspectTest extends BaseUnitTest {

    @Autowired
    private ProtobufValidatorAspect aspect;

    @Mock
    private JoinPoint joinPoint;

    @Mock
    private MethodSignature methodSignature;

    @BeforeEach
    void setUp() {
    }

    @Test
    void givenValidatorWithWrongName_whenFieldIsNotFound_thenSkipValidation() {
        LoanInitiateApplicationRequest loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId("123")
                .build();
        Validator validator = getValidator("testField", Validator.ValidationType.LETTER, "", "", false);
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});

        assertDoesNotThrow(() -> aspect.validateRequest(joinPoint, validator));
    }

    @Test
    void givenDigitPattern_whenPassedPatternIsNotMatchedWithPattern_thenThrowException() {
        LoanInitiateApplicationRequest loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId("124%0012")
                .build();
        Validator validator = getValidator("loanProductId", Validator.ValidationType.DIGIT, "", "", false);
        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});

        assertThrows(LoanGeneralException.class, () -> aspect.validateRequest(joinPoint, validator));
        loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId("select122")
                .build();

        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});
        assertThrows(LoanGeneralException.class, () -> aspect.validateRequest(joinPoint, validator));

        loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId("2412 *")
                .build();

        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});
        assertThrows(LoanGeneralException.class, () -> aspect.validateRequest(joinPoint, validator));
    }

    @Test
    void givenDigitPattern_whenPassedPatternIsMatchedWithPattern_thenDoesNotThrowException() {
        LoanInitiateApplicationRequest loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId("12412")
                .build();
        Validator validator = getValidator("loanProductId", Validator.ValidationType.DIGIT, "", "", false);
        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});

        assertDoesNotThrow(() -> aspect.validateRequest(joinPoint, validator));
        loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId("122.12")
                .build();

        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});
        assertDoesNotThrow(() -> aspect.validateRequest(joinPoint, validator));
    }

    @Test
    void givenLetterPattern_whenPassedPatternIsMatchedWithPattern_thenDoesNotThrowException() {
        LoanInitiateApplicationRequest loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId("val.ue")
                .build();
        Validator validator = getValidator("loanProductId", Validator.ValidationType.LETTER, "", "", false);
        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});

        assertDoesNotThrow(() -> aspect.validateRequest(joinPoint, validator));
        loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId("hello world.")
                .build();

        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});
        assertDoesNotThrow(() -> aspect.validateRequest(joinPoint, validator));
    }

    @Test
    void givenDigitAndLetterPattern_whenPassedPatternIsMatchedWithPattern_thenDoesNotThrowException() {
        LoanInitiateApplicationRequest loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId("val.2ue")
                .build();
        Validator validator = getValidator("loanProductId", Validator.ValidationType.DIGIT_AND_LETTER, "", "", false);
        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});

        assertDoesNotThrow(() -> aspect.validateRequest(joinPoint, validator));
        loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId("hello42 world.")
                .build();

        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});
        assertDoesNotThrow(() -> aspect.validateRequest(joinPoint, validator));
    }

    @Test
    void givenLetterPattern_whenPassedPatternIsNotMatchedWithPattern_thenThrowException() {
        LoanInitiateApplicationRequest loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId("12412")
                .build();
        Validator validator = getValidator("loanProductId", Validator.ValidationType.LETTER, "", "", false);
        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});

        assertThrows(LoanGeneralException.class, () -> aspect.validateRequest(joinPoint, validator));
        loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId("select122")
                .build();

        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});
        assertThrows(LoanGeneralException.class, () -> aspect.validateRequest(joinPoint, validator));

        loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId("asf#*")
                .build();

        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});
        assertThrows(LoanGeneralException.class, () -> aspect.validateRequest(joinPoint, validator));
    }

    @Test
    void givenDigitAndLetterPattern_whenPassedPatternIsNotMatchedWithPattern_thenThrowException() {
        LoanInitiateApplicationRequest loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId("12#412")
                .build();
        Validator validator = getValidator("loanProductId", Validator.ValidationType.DIGIT_AND_LETTER, "", "", false);
        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});

        assertThrows(LoanGeneralException.class, () -> aspect.validateRequest(joinPoint, validator));
        loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId("select!122")
                .build();

        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});
        assertThrows(LoanGeneralException.class, () -> aspect.validateRequest(joinPoint, validator));

        loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId("asf#*")
                .build();

        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});
        assertThrows(LoanGeneralException.class, () -> aspect.validateRequest(joinPoint, validator));
    }

    @Test
    void givenValidatorAndLoanInitiateApplicationRequest_whenSetMinAndMaxAreSet_thenThrowException() {
        LoanInitiateApplicationRequest loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId("124")
                .build();
        Validator validator1 = getValidator("loanProductId", Validator.ValidationType.NONE, "125", "", false);
        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});

        assertThrows(LoanGeneralException.class, () -> aspect.validateRequest(joinPoint, validator1));

        Validator validator2 = getValidator("loanProductId", Validator.ValidationType.NONE, "", "123", false);
        assertThrows(LoanGeneralException.class, () -> aspect.validateRequest(joinPoint, validator2));
    }

    @Test
    void givenLoanInitiateApplicationRequestAndValidatorWithNotEmptyTrue_whenFieldIsEmpty_thenThrowException() {
        LoanInitiateApplicationRequest loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId("")
                .build();
        Validator validator = getValidator("loanProductId", Validator.ValidationType.NONE, "", "", true);
        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});

        assertThrows(LoanGeneralException.class, () -> aspect.validateRequest(joinPoint, validator));
    }

    public static Stream<Arguments> mockValidProductId() {
        return Stream.of("LN_12/76",
                "123/6870",
                "/235",
                "124656",
                "1094/",
                "",
                "LN14/2516367",
                "LN/1534542376",
                "LN_/68967956").map(Arguments::of);
    }

    public static Stream<Arguments> mockInvalidProductId() {
        return Stream.of("LN_LN_12/76",
                "123/6870/",
                "/235LN_",
                "124LN656",
                "LN10_94",
                "LN__14/2516367",
                "_LN/1534542376",
                "LF_/68967956").map(Arguments::of);
    }


    @MethodSource("mockValidProductId")
    @ParameterizedTest
    void givenValidatorAndLoanInitiateApplicationRequest_whenAllInputRequestAreValid_thenDoesntThrowsException(String id) {
        LoanInitiateApplicationRequest loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId(id)
                .setLoanApplicationInitiateQuery(LoanApplicationInitiateQuery.newBuilder()
                        .setLoanProductId(id)
                        .build())
                .build();
        Validator validator1 = getValidator("loanProductId", Validator.ValidationType.OLD_ID, "", "", false);
        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});

        assertDoesNotThrow(() -> aspect.validateRequest(joinPoint, validator1));

        Validator validator2 = getValidator("loanApplicationInitiateQuery.loanProductId", Validator.ValidationType.OLD_ID, "", "", false);
        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});

        assertDoesNotThrow(() -> aspect.validateRequest(joinPoint, validator2));
    }

    @MethodSource("mockInvalidProductId")
    @ParameterizedTest
    void givenValidatorAndLoanInitiateApplicationRequest_whenAllInputRequestAreInvalid_thenThrowsException(String id) {
        LoanInitiateApplicationRequest loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId(id)
                .setLoanApplicationInitiateQuery(LoanApplicationInitiateQuery.newBuilder()
                        .setLoanProductId(id)
                        .build())
                .build();
        Validator validator1 = getValidator("loanProductId", Validator.ValidationType.OLD_ID, "", "", false);
        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});

        assertThrows(LoanGeneralException.class, () -> aspect.validateRequest(joinPoint, validator1));

        Validator validator2 = getValidator("loanApplicationInitiateQuery.loanProductId", Validator.ValidationType.OLD_ID, "", "", false);
        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});
        assertThrows(LoanGeneralException.class, () -> aspect.validateRequest(joinPoint, validator2));
    }

    private Validator getValidator(String fieldName, Validator.ValidationType validationType, String min, String max, boolean notEmpty) {
        return new Validator() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return Validator.class;
            }

            @Override
            public String name() {
                return fieldName;
            }

            @Override
            public ValidationType regex() {
                return validationType;
            }

            @Override
            public String min() {
                return min;
            }

            @Override
            public String max() {
                return max;
            }

            @Override
            public boolean notEmpty() {
                return notEmpty;
            }
        };
    }
}

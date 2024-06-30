package ir.rahgozin.loan.retail.base;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Locale;

@ActiveProfiles("test")
@ExtendWith(SpringExtension.class)
public class BaseUnitTest {
    @BeforeEach
    public void setUpLocale() {
        LocaleContextHolder.setLocale(new Locale("fa", "IR"));
    }
}

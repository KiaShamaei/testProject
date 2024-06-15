package ir.rahgozin.loan.retail.controller.testtools;

import com.ibm.icu.util.Calendar;
import io.swagger.annotations.Api;
import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.common.dateutils.PersianDateUtils;
import ir.rahgozin.loan.common.config.SystemConfig;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;

@RequestMapping("api/test-tools")
@RestController
@Scope("singleton")
@Api(value = "Testing tools")
@RequiredArgsConstructor
@Profile({"dev", "sit", "uat", "local"})
public class TestingToolsApiResource {
    final ApplicationEventPublisher eventPublisher;
    final SystemConfig systemConfig;

    @PutMapping("set-today")
    public TestDateResponse setToday(@RequestParam("year") final int year,
                                     @RequestParam("month") final int month,
                                     @RequestParam("day") final int day) {
        CurrentDateUtils.setCustomToday(PersianDateUtils.localDateOfPersian(year, month, day));
        return new TestDateResponse(CurrentDateUtils.getCurrentLocalDate());
    }

    @PutMapping("reset-today")
    public TestDateResponse resetToday() {
        CurrentDateUtils.resetToday();

        return new TestDateResponse(CurrentDateUtils.getCurrentLocalDate());
    }

    @GetMapping("get-today")
    public TestDateResponse getToday() {
        return new TestDateResponse(CurrentDateUtils.getCurrentLocalDate());
    }


    @Data
    static class TestDateResponse {
        private LocalDate miladiDate;
        private Calendar jalaliDate;

        public TestDateResponse(LocalDate miladiDate) {
            this.miladiDate = miladiDate;
            this.jalaliDate = PersianDateUtils.getPersianCalendar(miladiDate);
        }
    }

    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    @AllArgsConstructor
    static class TestTimeResponse {
        LocalTime endOfDay;
    }
}


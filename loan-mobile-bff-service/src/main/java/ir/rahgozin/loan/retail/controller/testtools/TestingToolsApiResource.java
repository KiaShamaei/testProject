package ir.rahgozin.loan.retail.controller.testtools;

import com.ibm.icu.util.Calendar;
import io.swagger.annotations.Api;
import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.common.dateutils.PersianDateUtils;
import ir.rahgozin.loan.common.config.SystemConfig;
import ir.rahgozin.loan.retail.infrastructure.utils.BffSystemConfig;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;

@RequestMapping("api/test-tools")
@RestController
@Api(value = "Testing tools")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Profile({"dev", "sit", "uat", "local"})
public class TestingToolsApiResource {
    final ApplicationEventPublisher eventPublisher;
    final SystemConfig systemConfig;
    final BffSystemConfig bffSystemConfig;
    @Value("${application.config.what-if-max-modes}")
    int whatIfMaxModes;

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

    @PutMapping("what-if/set-max-modes")
    public WhatIfMaxModesResponse setWhatIfMaxModes(@RequestParam("modes") final int modes) {
        bffSystemConfig.setWhatIfMaxModes(modes);
        return new WhatIfMaxModesResponse(bffSystemConfig.getWhatIfMaxModes());
    }

    @PutMapping("what-if/reset-max-modes")
    public WhatIfMaxModesResponse resetWhatIfMaxModes() {
        bffSystemConfig.setWhatIfMaxModes(whatIfMaxModes);
        return new WhatIfMaxModesResponse(bffSystemConfig.getWhatIfMaxModes());
    }

    @GetMapping("what-if/get-max-modes")
    public WhatIfMaxModesResponse getWhatIfMaxModes() {
        return new WhatIfMaxModesResponse(bffSystemConfig.getWhatIfMaxModes());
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

    @Data
    @AllArgsConstructor
    static class WhatIfMaxModesResponse {
        private int modes;
    }

    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    @AllArgsConstructor
    static class TestTimeResponse {
        LocalTime endOfDay;
    }
}


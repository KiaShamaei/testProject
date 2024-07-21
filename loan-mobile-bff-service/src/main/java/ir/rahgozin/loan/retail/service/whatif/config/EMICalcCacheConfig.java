package ir.rahgozin.loan.retail.service.whatif.config;

import ir.rahgozin.loan.cache.model.ConfigurableCache;
import ir.rahgozin.loan.cache.model.dto.CacheConfigDto;
import ir.rahgozin.loan.common.config.SystemConfig;
import ir.rahgozin.loanschedule.schedule.data.LoanScheduleDataResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EMICalcCacheConfig implements ConfigurableCache {

    public static final String EMI_LOAN_SCHEDULES = "EMI-loan-schedules";
    final SystemConfig systemConfig;

    @Override
    public List<CacheConfigDto> getConfigs() {
        return List.of(buildEMICalcCacheConfig());
    }

    private CacheConfigDto buildEMICalcCacheConfig() {
        return CacheConfigDto.builder()
                .isCollection(true)
                .collectionType(List.class)
                .name(EMI_LOAN_SCHEDULES)
                .ttl(Duration.ofHours(systemConfig.getEmiCalcLoanScheduleCacheTtl()))
                .ttlCleanable(Duration.ofHours(systemConfig.getEmiCalcLoanScheduleCacheTtlCleanable()))
                .valueType(LoanScheduleDataResponse.class)
                .build();
    }
}

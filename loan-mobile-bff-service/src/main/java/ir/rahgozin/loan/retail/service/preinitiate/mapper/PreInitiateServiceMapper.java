package ir.rahgozin.loan.retail.service.preinitiate.mapper;

import ir.rahgozin.common.dateutils.PersianDateUtils;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineCustomerActionDto;
import ir.rahgozin.loan.retail.infrastructure.config.MapstructConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import solutions.saman.bluebank.LoanApplicationAction;

import java.time.ZonedDateTime;
import java.util.Objects;

@Mapper(config = MapstructConfig.class)
public interface PreInitiateServiceMapper {
    @Mapping(target = "id", source = "userActionDto.referenceNumber")
    @Mapping(target = "effectiveDate", expression = "java(mapActionDate(userActionDto.getEffectiveDate(), datePattern))")
    @Mapping(target = "title", source = "userActionDto.description")
    @Mapping(target = "amount", source = "userActionDto.amount")
    LoanApplicationAction mapCustomerActionDto(CreditEngineCustomerActionDto userActionDto, String datePattern);

    @Named("mapActionDate")
    default String mapActionDate(ZonedDateTime dateTime, String datePattern) {
        if (Objects.isNull(dateTime)) {
            return "";
        }
        return PersianDateUtils.getPersianDateByPattern(dateTime, datePattern, PersianDateUtils.PERSIAN_LOCALE);
    }
}

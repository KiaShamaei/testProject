package ir.rahgozin.loan.retail.infrastructure.validatior;


import com.google.protobuf.GeneratedMessageV3;
import com.nimbusds.oauth2.sdk.util.StringUtils;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.infrastructure.constants.GlobalSystemConstant;
import ir.rahgozin.loan.retail.infrastructure.exception.MobileExceptionErrorCodeEnum;
import ir.rahgozin.loan.retail.infrastructure.header.ProfileInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.AppVersionUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.ProtobufUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.retail.service.app.AppManagementService;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import solutions.saman.base.RequestContext;
import solutions.saman.bluebank.AccountNumber;
import solutions.saman.bluebank.AccountProfileType;

import java.util.Arrays;
import java.util.Optional;


@Log4j2
@Aspect
@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ValidationAccountAspect {

    AppManagementService appManagementService;
    BFFConfigurationService configurationService;
    private final ProtoMapperUtil protoMapperUtil;

    @Before("execution(* ir.rahgozin.loan.retail.controller.rpc..*.*(..))")
    public void validateAccountNumberField(JoinPoint joinPoint) {
        GeneratedMessageV3 protobufRequest = extractProtobufRequest(joinPoint);
        if (protobufRequest == null) {
            log.info("Protobuf request is null during validation of checking account number {}", joinPoint.getSignature().getName());
            return; // Skip validation
        }

        RequestContext requestContext = ProtobufUtil.getChainedFieldValue(protobufRequest, "context");
        String appVersion = appManagementService.getVersionFormatted(requestContext);
        String minRequiredVersion = configurationService
                .get(BFFConfigurationEnum.APP_MIN_VERSION_REQUIRED_FOR_GETTING_ACCOUNT_NUMBER)
                .getStringValue();

        var profileInfo = extractProfileInfo(requestContext);

        // Only validate if the feature is enabled
        if (AppVersionUtil.isVersionGreaterThanOrEqual(appVersion, minRequiredVersion) &&
            StringUtils.isBlank(profileInfo.accountNumber())) {
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_REQUIRED_ACCOUNT_NUMBER_IS_NOT_PROVIDED);
        }
        Optional<RequestAttributes> requestAttributes = Optional.ofNullable(RequestContextHolder.getRequestAttributes());
        if (!StringUtils.isBlank(profileInfo.accountNumber()) && requestAttributes.isPresent()) {
            log.info("Account number received and set in ServletContext: {}", profileInfo);
            RequestContextHolder.getRequestAttributes().setAttribute(GlobalSystemConstant.PROFILE_INFO, profileInfo, RequestAttributes.SCOPE_REQUEST);
        }
    }

    private GeneratedMessageV3 extractProtobufRequest(JoinPoint joinPoint) {
        return (GeneratedMessageV3) Arrays.stream(joinPoint.getArgs())
                .filter(GeneratedMessageV3.class::isInstance)
                .findFirst()
                .orElse(null);
    }

    private ProfileInfo extractProfileInfo(RequestContext requestContext) {
        AccountNumber accountNumber = requestContext.getAccountProfileInfo().getAccountNumber();
        String profileId = requestContext.getAccountProfileInfo().getProfileId();
        AccountProfileType profileType = requestContext.getAccountProfileInfo().getProfileType();
        return new ProfileInfo(accountNumber.getRawValue(), profileId, protoMapperUtil.toProfileType(profileType));
    }


}

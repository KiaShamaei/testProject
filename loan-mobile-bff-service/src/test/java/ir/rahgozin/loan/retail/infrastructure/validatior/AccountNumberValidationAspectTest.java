package ir.rahgozin.loan.retail.infrastructure.validatior;

import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.retail.repository.bffconfiguration.entity.BFFConfiguration;
import ir.rahgozin.loan.retail.service.app.impl.AppManagementServiceImpl;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.aspectj.lang.JoinPoint;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import solutions.saman.base.App;
import solutions.saman.base.RequestContext;
import solutions.saman.base.Version;
import solutions.saman.bluebank.services.LoanAutoRepaymentStatusUpdateRequest;
import solutions.saman.bluebank.services.LoanInitiateApplicationRequest;
import solutions.saman.bluebank.services.LoanListProductsRequest;
import solutions.saman.bluebank.services.LoanRegisterApplicationRequest;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.when;

@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({
        ValidationAccountAspect.class,
        BFFConfigurationService.class,
        AppManagementServiceImpl.class,

})
public class AccountNumberValidationAspectTest extends BaseUnitTest {


    @Autowired
    private ValidationAccountAspect validationAccountAspect;
    @MockBean
    private BFFConfigurationService configurationService;

    @Autowired
    private AppManagementServiceImpl appManagementService;

    @Mock
    private JoinPoint joinPoint;

    /**
     * @Description : We need to verify that after each call any APIs we compare the version of App with config and decide about the
       necessity of getting accountNumber
     * GIVEN LoanInitiateApplicationRequest Without accountNumber and appVersion higher than the one returning in configuration
     * WHEN Call any APIS
     * THEN throw exception
     */
    @BeforeEach
    void setUp() {
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));
    }

    @Test
    void givenLoanInitiateApplicationRequestWithLowAppVersion_whenAnyApisCall_thenThrowException() {
        LoanInitiateApplicationRequest loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId("123")
                .setContext(RequestContext.newBuilder()
                        .setApp(App.newBuilder().setVersion(Version.newBuilder().setMajor(4).setMinor(0).setBuild(0)))).build();

        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});

        BFFConfiguration bffConfiguration = new BFFConfiguration();
        bffConfiguration.setValue("3.0.0");

        String appVersion = appManagementService.getVersionFormatted(loanInitiateApplicationRequest.getContext());
        when(configurationService.get(BFFConfigurationEnum.APP_MIN_VERSION_REQUIRED_FOR_GETTING_ACCOUNT_NUMBER))
                .thenReturn(bffConfiguration);

        assertThrows(LoanGeneralException.class, () -> validationAccountAspect.validateAccountNumberField(joinPoint));
    }

    /**
     * @Description : We need to verify that after each call any APIs we compare the version of App with config and decide about the
       necessity of getting accountNumber
     * GIVEN LoanInitiateApplicationRequest Without accountNumber(OLD VERSION) and appVersion lower than the one returning in configuration
     * WHEN Call any APIS
     * THEN DOES NOT throw exception
     */
    @Test
    public void  givenLoanInitiateApplicationRequestWithHighAppVersion_whenAnyApisCall_thenDoesThrowException() {

        LoanInitiateApplicationRequest loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId("123")
                .setContext(RequestContext.newBuilder()
                        .setApp(App.newBuilder().setVersion(Version.newBuilder().setMajor(1).setMinor(0).setBuild(0)))).build();

        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});

        BFFConfiguration bffConfiguration = new BFFConfiguration();
        bffConfiguration.setValue("2.0.0");

        String appVersion = appManagementService.getVersionFormatted(loanInitiateApplicationRequest.getContext());
        when(configurationService.get(BFFConfigurationEnum.APP_MIN_VERSION_REQUIRED_FOR_GETTING_ACCOUNT_NUMBER))
                .thenReturn(bffConfiguration);

        Assertions.assertDoesNotThrow(() -> validationAccountAspect.validateAccountNumberField(joinPoint));

    }
    /**
     * @Description : We need to verify that after each call any APIs we compare the version of App with config and decide about the
       necessity of getting accountNumber (check the edge)
     * GIVEN LoanInitiateApplicationRequest Without accountNumber(OLD VERSION) and appVersion ** equal ** to the one returning in configuration
     * WHEN Call any APIS
     * THEN throw exception
     */
    @Test
    public void  givenLoanInitiateApplicationRequestWithEqualAppVersion_whenAnyApisCall_thenDoesThrowException() {

        LoanInitiateApplicationRequest loanInitiateApplicationRequest = LoanInitiateApplicationRequest.newBuilder()
                .setLoanProductId("123")
                .setContext(RequestContext.newBuilder()
                        .setApp(App.newBuilder().setVersion(Version.newBuilder().setMajor(1).setMinor(0).setBuild(0)))).build();

        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});

        BFFConfiguration bffConfiguration = new BFFConfiguration();
        bffConfiguration.setValue("1.0.0");

        String appVersion = appManagementService.getVersionFormatted(loanInitiateApplicationRequest.getContext());
        when(configurationService.get(BFFConfigurationEnum.APP_MIN_VERSION_REQUIRED_FOR_GETTING_ACCOUNT_NUMBER))
                .thenReturn(bffConfiguration);

        assertThrows(LoanGeneralException.class, () -> validationAccountAspect.validateAccountNumberField(joinPoint));

    }

    /**
     * @Description : We need to verify that after each call any APIs we compare the version of App with config and decide about the
       necessity of getting accountNumber
     * GIVEN LoanRegisterApplicationRequest Without  ** mainAccountNumber ** and appVersion higher than the one returning in configuration
     * WHEN Call any APIS
     * THEN throw exception
     */
    @Test
    public void  givenLoanRegisterApplicationRequestWithHighAppVersionAndMainAccountNumber_whenAnyApisCall_thenThrowException() {
        LoanRegisterApplicationRequest loanInitiateApplicationRequest = LoanRegisterApplicationRequest.newBuilder()
                .setLoanProductId("123")
                .setContext(RequestContext.newBuilder()
                        .setApp(App.newBuilder().setVersion(Version.newBuilder().setMajor(3).setMinor(0).setBuild(0)))).build();

        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});

        BFFConfiguration bffConfiguration = new BFFConfiguration();
        bffConfiguration.setValue("2.0.0");

        String appVersion = appManagementService.getVersionFormatted(loanInitiateApplicationRequest.getContext());
        when(configurationService.get(BFFConfigurationEnum.APP_MIN_VERSION_REQUIRED_FOR_GETTING_ACCOUNT_NUMBER))
                .thenReturn(bffConfiguration);

        assertThrows(LoanGeneralException.class, () -> validationAccountAspect.validateAccountNumberField(joinPoint));

    }

    /**
     * @Description : We need to verify that after each call any APIs we compare the version of App with config and decide about the
    necessity of getting accountNumber
     * GIVEN LoanRegisterApplicationRequest Without  ** mainAccountNumber ** and appVersion lower than the one returning in configuration
     * WHEN Call any APIS
     * THEN does not throw exception
     */
    @Test
    public void  givenLoanRegisterApplicationRequestWithHighAppVersionAndMainAccountNumber_whenAnyApisCall_thenDoesNotThrowException() {
        LoanRegisterApplicationRequest loanInitiateApplicationRequest = LoanRegisterApplicationRequest.newBuilder()
                .setLoanProductId("123")
                .setContext(RequestContext.newBuilder()
                        .setApp(App.newBuilder().setVersion(Version.newBuilder().setMajor(1).setMinor(0).setBuild(0)))).build();

        when(joinPoint.getArgs()).thenReturn(new Object[]{loanInitiateApplicationRequest});

        BFFConfiguration bffConfiguration = new BFFConfiguration();
        bffConfiguration.setValue("2.0.0");

        String appVersion = appManagementService.getVersionFormatted(loanInitiateApplicationRequest.getContext());
        when(configurationService.get(BFFConfigurationEnum.APP_MIN_VERSION_REQUIRED_FOR_GETTING_ACCOUNT_NUMBER))
                .thenReturn(bffConfiguration);

        Assertions.assertDoesNotThrow(() -> validationAccountAspect.validateAccountNumberField(joinPoint));
    }

    /**
     * @Description : We need to verify that after each call any APIs we compare the version of App with config and decide about the
       necessity of getting accountNumber
     * GIVEN LoanListProductsRequest ** without any type of account Number ** and appVersion higher than the one returning in configuration
     * WHEN Call any APIS ** Without any type of account Number field in Original Request **
     * THEN DOES NOT throw exception
     */
    @Test
    public void  givenLoanListProductsRequestWithNoAccountNumberInputAndHighVersionApp_whenAnyApisCall_thenDoesNotThrowException() {
        LoanListProductsRequest loanListProductsRequest = LoanListProductsRequest.newBuilder()
                .setContext(RequestContext.newBuilder()
                        .setApp(App.newBuilder().setVersion(Version.newBuilder().setMajor(5).setMinor(0).setBuild(0)))).build();
        when(joinPoint.getArgs()).thenReturn(new Object[]{loanListProductsRequest});

        BFFConfiguration bffConfiguration = new BFFConfiguration();
        bffConfiguration.setValue("3.0.0");

        String appVersion = appManagementService.getVersionFormatted(loanListProductsRequest.getContext());
        when(configurationService.get(BFFConfigurationEnum.APP_MIN_VERSION_REQUIRED_FOR_GETTING_ACCOUNT_NUMBER))
                .thenReturn(bffConfiguration);

        Assertions.assertDoesNotThrow(() -> validationAccountAspect.validateAccountNumberField(joinPoint));

    }


    /**
     * @Description : We need to verify that after each call any APIs we compare the version of App with config and decide about the
       necessity of getting accountNumber
     * GIVEN LoanAutoRepaymentStatusUpdateRequest Without ** accountId ** and appVersion lower than the one returning in configuration
     * WHEN Call any APIS
     * THEN DOES NOT throw exception     */
    @Test
    public void  givenLoanAutoRepaymentStatusUpdateRequestWithNoAccountIdInRequestAndLowVersionApp_whenAnyApisCall_thenDoesNotThrowException() {
        LoanAutoRepaymentStatusUpdateRequest loanAutoRepaymentStatusUpdateRequest = LoanAutoRepaymentStatusUpdateRequest.newBuilder()
                .setContext(RequestContext.newBuilder()
                        .setApp(App.newBuilder().setVersion(Version.newBuilder().setMajor(2).setMinor(0).setBuild(0)))).build();
        when(joinPoint.getArgs()).thenReturn(new Object[]{loanAutoRepaymentStatusUpdateRequest});

        BFFConfiguration bffConfiguration = new BFFConfiguration();
        bffConfiguration.setValue("3.0.0");

        String appVersion = appManagementService.getVersionFormatted(loanAutoRepaymentStatusUpdateRequest.getContext());
        when(configurationService.get(BFFConfigurationEnum.APP_MIN_VERSION_REQUIRED_FOR_GETTING_ACCOUNT_NUMBER))
                .thenReturn(bffConfiguration);

        Assertions.assertDoesNotThrow(() -> validationAccountAspect.validateAccountNumberField(joinPoint));

    }

    /**
     * @Description : We need to verify that after each call any APIs we compare the version of App with config and decide about the
    necessity of getting accountNumber
     * GIVEN LoanAutoRepaymentStatusUpdateRequest Without ** accountId ** and appVersion higher than the one returning in configuration
     * WHEN Call any APIS
     * THEN throw exception     */
    @Test
    public void  givenLoanAutoRepaymentStatusUpdateRequestWithNoAccountIdInRequestAndHighVersionApp_whenAnyApisCall_thenThrowException() {
        LoanAutoRepaymentStatusUpdateRequest loanAutoRepaymentStatusUpdateRequest = LoanAutoRepaymentStatusUpdateRequest.newBuilder()
                .setContext(RequestContext.newBuilder()
                        .setApp(App.newBuilder().setVersion(Version.newBuilder().setMajor(4).setMinor(0).setBuild(0)))).build();
        when(joinPoint.getArgs()).thenReturn(new Object[]{loanAutoRepaymentStatusUpdateRequest});

        BFFConfiguration bffConfiguration = new BFFConfiguration();
        bffConfiguration.setValue("3.0.0");

        String appVersion = appManagementService.getVersionFormatted(loanAutoRepaymentStatusUpdateRequest.getContext());
        when(configurationService.get(BFFConfigurationEnum.APP_MIN_VERSION_REQUIRED_FOR_GETTING_ACCOUNT_NUMBER))
                .thenReturn(bffConfiguration);

        assertThrows(LoanGeneralException.class, () -> validationAccountAspect.validateAccountNumberField(joinPoint));

    }

}

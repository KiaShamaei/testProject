package ir.rahgozin.loan.retail.service.installment.Impl;

import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.client.loanestablishment.LoanScheduleRepaymentFeignHandler;
import ir.rahgozin.loan.retail.client.party.PartyFeignHandler;
import ir.rahgozin.loan.retail.client.party.model.CustomerInfoDTO;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.StringMapperUtil;
import ir.rahgozin.loan.retail.model.dto.InstallmentRepaymentDetailsDto;
import ir.rahgozin.loan.retail.service.condition.mapper.ConditionTemplateMapper;
import ir.rahgozin.loan.retail.service.installment.InstallmentService;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import solutions.saman.base.Person;
import solutions.saman.bluebank.AccountNumber;
import solutions.saman.bluebank.GuarantorRepaymentDetails;
import solutions.saman.bluebank.InstallmentRepaymentDetails;
import solutions.saman.bluebank.services.LoanInstallmentRepaymentDetailsRequest;
import solutions.saman.bluebank.services.LoanInstallmentRepaymentDetailsResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
@Service
@Log4j2(topic = "service")
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InstallmentServiceImpl implements InstallmentService {
    LoanScheduleRepaymentFeignHandler loanScheduleRepaymentFeignHandler;
    final PartyFeignHandler partyFeignHandler;
    ConditionTemplateMapper conditionTemplateMapper;
    ProtoMapperUtil protoMapperUtil;


    @Override
    public LoanInstallmentRepaymentDetailsResponse getInstallmentRepaymentDetail(String requestId, LoanInstallmentRepaymentDetailsRequest request) {

        LoanInstallmentRepaymentDetailsResponse.Builder builder = LoanInstallmentRepaymentDetailsResponse.newBuilder();

        int repaymentNumber = request.getInstallmentRepaymentDetailQuery().getRepaymentNumber();
        AccountNumber accountNumber = request.getInstallmentRepaymentDetailQuery().getLoanAccountId();
        log.info("getting account number in installment detail: {}", accountNumber.getRawValue());

        InstallmentRepaymentDetailsDto repaymentDtoDetails = loanScheduleRepaymentFeignHandler
                .getInstallmentRepaymentDetail(accountNumber.getRawValue(), repaymentNumber);
        log.info("getting repaymentDtoDetails from loan: {}", repaymentDtoDetails);

        List<InstallmentRepaymentDetailsDto.GuarantorRepaymentDetails> guarantorRepaymentDetails =
                repaymentDtoDetails.getGuarantorRepayments();

        AtomicInteger index = new AtomicInteger(0);
        List<GuarantorRepaymentDetails> guarantorDetailsList = guarantorRepaymentDetails.stream()
                .map(detail -> {
                    int currentIndex = index.getAndIncrement();

                    CustomerInfoDTO customerInfoDTO = getBorrowerInfo(detail.getCif());
                    Person person = conditionTemplateMapper.toPerson(customerInfoDTO);
                    log.info("Set guarantor info by cif: {}", detail.getCif());
                    return GuarantorRepaymentDetails.newBuilder()
                            .setRepaidAmount(protoMapperUtil.mapAmount(detail.getPaidAmount()))
                            .setGuarantor(person)
                            .setRepaidAmountTitle(StringMapperUtil.getGuarantorPaymentTitleDescription(currentIndex))
                            .setGuarantorTitle(StringMapperUtil.getGuarantorTitleDescription(currentIndex))
                            .build();
                })
                .toList();

        InstallmentRepaymentDetails.Builder installmentRepaymentDetailsBuilder = InstallmentRepaymentDetails.newBuilder()
                .setInstallmentNumber(repaymentNumber)
                .setInstallmentAmount(protoMapperUtil.mapAmount(repaymentDtoDetails.getInstallmentAmount()))
                .setBorrowerRepaidAmount(protoMapperUtil.mapAmount(repaymentDtoDetails.getBorrowerPaidAmount()))
                .addAllGuarantorsRepaymentDetails(guarantorDetailsList);

        BigDecimal unpaidAmount = repaymentDtoDetails.getInstallmentUnpaidAmount();
        if (unpaidAmount != null && unpaidAmount.compareTo(BigDecimal.ZERO) != 0) {
            installmentRepaymentDetailsBuilder.setInstallmentUnpaidAmount(protoMapperUtil.mapAmount(unpaidAmount));
        }

        builder.setRepaymentDetails(installmentRepaymentDetailsBuilder);
        builder.setContext(protoMapperUtil.buildResponseContext(request.getContext().getRequestId()));
        return builder.build();
    }

    private CustomerInfoDTO getBorrowerInfo(String borrowerCif) {
        log.info("Retrieve borrower info by cif: {}", borrowerCif);
        return Optional.ofNullable(partyFeignHandler.getCustomerInfo(borrowerCif))
                .orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND));
    }
}

package ir.rahgozin.loan.retail.model.mapper;

import ir.rahgozin.loan.retail.infrastructure.config.MapstructConfig;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import org.mapstruct.*;
import solutions.saman.bluebank.LoanApplicationGuarantorInfo;
import solutions.saman.bluebank.LoanApplicationGuarantorStatus;

@Mapper(config = MapstructConfig.class)
public interface GuarantorMapper {

    @Mapping(target = "guarantorIndex", source = "index", conditionExpression = "java(guarantorDTO.getIndex() != null)")
    @Mapping(target = "customerId", source = "cif", conditionExpression = "java(guarantorDTO.getCif() != null)")
    @Mapping(target = "guarantorStatus", source = "status", qualifiedByName = "toLoanApplicationGuarantorStatus")
    LoanApplicationGuarantorInfo toLoanApplicationGuarantorInfo(GuarantorDTO guarantorDTO);

    @Named("toLoanApplicationGuarantorStatus")
    @ValueMapping(target = "LOAN_APPLICATION_GUARANTOR_STATUS_WAITING_FOR_APPROVE", source = "WAITING_FOR_APPROVE")
    @ValueMapping(target = "LOAN_APPLICATION_GUARANTOR_STATUS_APPROVED", source = "APPROVED")
    @ValueMapping(target = "LOAN_APPLICATION_GUARANTOR_STATUS_NOT_APPROVED", source = "NOT_APPROVED")
    @ValueMapping(target = "LOAN_APPLICATION_GUARANTOR_STATUS_WAITING_FOR_INQUIRY", source = "WAITING_FOR_INQUIRY")
    @ValueMapping(target = "LOAN_APPLICATION_GUARANTOR_STATUS_INQUIRY_ACCEPTED", source = "INQUIRY_ACCEPTED")
    @ValueMapping(target = "LOAN_APPLICATION_GUARANTOR_STATUS_INQUIRY_REJECTED", source = "INQUIRY_REJECTED")
    @ValueMapping(target = "LOAN_APPLICATION_GUARANTOR_STATUS_WAITING_FOR_SIGN", source = "WAITING_FOR_SIGN")
    @ValueMapping(target = "LOAN_APPLICATION_GUARANTOR_STATUS_SIGNED", source = "SIGNED")
    @ValueMapping(target = "LOAN_APPLICATION_GUARANTOR_STATUS_WAITING_FOR_CUSTOMER_SIGN", source = "WAITING_FOR_CUSTOMER_SIGN")
    @ValueMapping(target = "LOAN_APPLICATION_GUARANTOR_STATUS_INIT", source = "INIT")
    @ValueMapping(target = "LOAN_APPLICATION_GUARANTOR_STATUS_GUARANTEED", source = "GUARANTEED")
    @ValueMapping(target = "LOAN_APPLICATION_GUARANTOR_STATUS_INQUIRY_EXPIRED", source = "INQUIRY_EXPIRED")
    @ValueMapping(target = "LOAN_APPLICATION_GUARANTOR_STATUS_UNSPECIFIED", source = MappingConstants.ANY_UNMAPPED)
    LoanApplicationGuarantorStatus toLoanApplicationGuarantorStatus(GuarantorDTO.GuarantorStatus guarantorStatus);
}

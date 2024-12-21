package ir.rahgozin.loan.retail.adapter.loanguarantee.impl;

import ir.rahgozin.loan.retail.adapter.loanguarantee.LoanGuaranteeAdapter;
import ir.rahgozin.loan.retail.adapter.loanguarantee.template.LoanGuaranteeTemplate;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeRequestDTO;
import ir.rahgozin.loan.retail.model.mapper.GuarantorMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import solutions.saman.bluebank.LoanGuarantee;
import solutions.saman.bluebank.LocalizedLoanGuaranteeStatus;

@Log4j2
@RequiredArgsConstructor
@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanGuaranteeAdapterImpl implements LoanGuaranteeAdapter {
    final GuarantorMapper guarantorMapper;
    final ProtoMapperUtil protoMapperUtil;
    final ImageAssetFactory imageAssetFactory;
    final GlobalAppInfo globalAppInfo;

    @Override
    public LoanGuarantee adaptLoanGuaranteeRequest(LoanGuaranteeRequestDTO loanGuaranteeRequestDTO) {
        String localizedDescription = MessageUtil.getMessage(LoanGuaranteeTemplate.builder()
                .page(LoanGuaranteeTemplate.Page.HOMEPAGE)
                .status(loanGuaranteeRequestDTO.getGuarantorStatus())
                .build());
        log.info("localizedDescription: {} set for guarantee status: {}", localizedDescription, loanGuaranteeRequestDTO.getGuarantorStatus());
        return LoanGuarantee.newBuilder().setGuaranteeId(loanGuaranteeRequestDTO.getGuaranteeId())
                .setLoanAmount(protoMapperUtil.mapAmount(loanGuaranteeRequestDTO.getLoanAmount()))
                .setIcon(imageAssetFactory.createImagePath(globalAppInfo.getGuaranteeImagePath(), globalAppInfo.getGuaranteeImagePath()))
                .setGuaranteeStatus(LocalizedLoanGuaranteeStatus.newBuilder()
                        .setRawValue(guarantorMapper.toLoanApplicationGuarantorStatus(loanGuaranteeRequestDTO.getGuarantorStatus()))
                        .setLocalizedDescription(localizedDescription))
                .build();
    }
}

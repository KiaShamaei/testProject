package ir.rahgozin.loan.retail.adapter.loanguarantee.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.retail.adapter.loanguarantee.LoanGuaranteeAdapter;
import ir.rahgozin.loan.retail.adapter.loanguarantee.template.LoanGuaranteeTemplate;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeDTO;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeRequestDTO;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.model.mapper.GuarantorMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import solutions.saman.bluebank.LoanGuarantee;
import solutions.saman.bluebank.LocalizedLoanGuaranteeStatus;

import java.util.Objects;
import java.util.Optional;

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
                //todo if the loan app status is inquiry, instead of guarantee status that is guarantor state must be replaced by the app state,
                // it is a too horrible way to meet the requirement,
                // But I have to because the approach was unfortunately selected before
                .setRawValue(guarantorMapper.toLoanApplicationGuarantorStatus(loanGuaranteeRequestDTO.getGuarantorStatus()))
                .setLocalizedDescription(localizedDescription))
            .setDescription(MessageUtil.getMessage(MessageKey.LOAN_GUARANTEE_DESCRIPTION))
            .build();
    }

    @Override
    public LoanGuarantee adaptLoanGuaranteeDTO(LoanGuaranteeDTO loanGuarantee) {
        String cif = SecurityUtils.getCif();
        LoanGuarantee.Builder loanGuaranteeBuilder = LoanGuarantee.newBuilder();

        if (Objects.nonNull(loanGuarantee.getGuarantorDetail().getGuarantors())) {
            log.info("adapting current guarantor info during loan guarantee adaption");
            Optional<GuarantorDTO> optionalGuarantorDTO = loanGuarantee.getGuarantorDetail().getGuarantors()
                .stream()
                .filter(guarantor -> cif.equals(guarantor.getCif()))
                .findFirst();

            optionalGuarantorDTO.ifPresent(guarantorDTO -> {
                String localizedDescription = MessageUtil.getMessage(LoanGuaranteeTemplate.builder()
                    .page(LoanGuaranteeTemplate.Page.HOMEPAGE)
                    .status(guarantorDTO.getStatus())
                    .build());

                loanGuaranteeBuilder.setGuaranteeStatus(LocalizedLoanGuaranteeStatus.newBuilder()
                    .setRawValue(guarantorMapper.toLoanApplicationGuarantorStatus(guarantorDTO.getStatus()))
                    .setLocalizedDescription(localizedDescription));
            });
        }

        return loanGuaranteeBuilder
            .setLoanAmount(protoMapperUtil.mapAmount(loanGuarantee.getLoanApplicationInfo().getPrincipalAmount()))
            .setGuaranteeAmount(protoMapperUtil.mapAmount(loanGuarantee.getLoanApplicationInfo().getTotalRepaymentAmount()))
            .setGuaranteeId(loanGuarantee.getGuaranteeId())
            .setTotalRepaymentAmount(protoMapperUtil.mapAmount(loanGuarantee.getLoanApplicationInfo().getTotalRepaymentAmount()))
            .setIcon(imageAssetFactory.createImagePath(globalAppInfo.getGuaranteeImagePath(), globalAppInfo.getGuaranteeImagePath()))
            .build();
    }
}

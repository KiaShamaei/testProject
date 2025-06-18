package ir.rahgozin.loan.retail.adapter.loanguarantee.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.retail.adapter.loanguarantee.LoanGuaranteeAdapter;
import ir.rahgozin.loan.retail.adapter.loanguarantee.template.LoanGuaranteeTemplate;
import ir.rahgozin.loan.retail.infrastructure.constants.GlobalSystemConstant;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.MessageUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.PlaceHolderUtil;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.model.dto.GuarantorDTO;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeDTO;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeRequestDTO;
import ir.rahgozin.loan.retail.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.retail.model.enumuration.MessageKey;
import ir.rahgozin.loan.retail.model.mapper.GuarantorMapper;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import solutions.saman.base.URI;
import solutions.saman.bluebank.LoanGuarantee;
import solutions.saman.bluebank.LocalizedLoanGuaranteeStatus;

import java.util.Map;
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
    final BFFConfigurationService configurationService;
    final PlaceHolderUtil placeHolderUtil;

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
            .setDescription(MessageUtil.getMessage(MessageKey.LOAN_GUARANTEE_DESCRIPTION))
            .setActionUri(URI.newBuilder().setAbsoluteString(getActionUri(loanGuaranteeRequestDTO)).build())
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

    private String getActionUri(LoanGuaranteeRequestDTO loanGuaranteeRequest) {
        String pageUri;
        if (GuarantorDTO.GuarantorStatus.GUARANTEED.equals(loanGuaranteeRequest.getGuarantorStatus())) {
            pageUri = configurationService.getGeneralConfig(BFFConfigurationEnum.LOAN_GUARANTEE_DETAILS_PAGE_DEEP_LINK).getStringValue();
        } else {
            pageUri = configurationService.getGeneralConfig(BFFConfigurationEnum.GUARANTEE_TEMPLATE_PAGE_DEEP_LINK).getStringValue();
        }
        pageUri = placeHolderUtil.render(pageUri, Map.of("loanGuaranteeRequest", loanGuaranteeRequest));
        return GlobalSystemConstant.BASE_ACTION_URI.concat(pageUri);
    }

}

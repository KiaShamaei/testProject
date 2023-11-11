package ir.rahgozin.loan.mobilebff.service.sectioninquiry.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.loaninterface.loanorigination.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.loaninterface.loanorigination.port.LoanOriginationService;
import ir.rahgozin.loan.loaninterface.onboarding.dto.ProductStatusDto;
import ir.rahgozin.loan.loaninterface.onboarding.port.ProductOnboardingPort;
import ir.rahgozin.loan.mobilebff.mapper.loanapplication.LoanApplicationBuilder;
import ir.rahgozin.loan.mobilebff.mapper.loanproduct.LoanProductBuilder;
import ir.rahgozin.loan.mobilebff.mapper.loansummary.LoanSummaryBuilder;
import ir.rahgozin.loan.mobilebff.model.banner.Banner;
import ir.rahgozin.loan.mobilebff.model.entity.Product;
import ir.rahgozin.loan.mobilebff.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.mobilebff.model.enumuration.SectionType;
import ir.rahgozin.loan.mobilebff.model.section.Section;
import ir.rahgozin.loan.mobilebff.service.BFFConfigurationService;
import ir.rahgozin.loan.mobilebff.service.app.AppManagementService;
import ir.rahgozin.loan.mobilebff.service.banner.BannerService;
import ir.rahgozin.loan.mobilebff.service.product.ProductService;
import ir.rahgozin.loan.mobilebff.service.section.SectionService;
import ir.rahgozin.loan.mobilebff.service.sectioninquiry.SectionInquiryService;
import ir.rahgozin.loan.mobilebff.service.sectioninquiry.mapper.SectionInquiryMapper;
import ir.rahgozin.loan.mobilebff.service.sectioninquiry.model.BannerDTO;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import solutions.saman.base.RequestContext;
import solutions.saman.bluebank.LoanBanner;
import solutions.saman.bluebank.LoanSummary;
import solutions.saman.bluebank.SectionItem;
import solutions.saman.bluebank.services.GetSectionsResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SectionInquiryServiceImpl implements SectionInquiryService {
    final LoanOriginationService loanOriginationService;
    final ProductOnboardingPort onboardingPort;
    final SectionService sectionService;
    final BannerService bannerService;
    final SectionInquiryMapper sectionInquiryMapper;
    final ProductService productService;
    final LoanApplicationBuilder loanApplicationBuilder;
    final LoanProductBuilder loanProductBuilder;
    final AppManagementService appManagementService;
    final LoanSummaryBuilder loanSummaryBuilder;
    final BFFConfigurationService bffConfigurationService;


    public GetSectionsResponse sectionInquiry(RequestContext context) {
        String appVersion = appManagementService.getVersionFormatted(context);
        String cif = SecurityUtils.getCif();
        GetSectionsResponse.Builder getSectionsResponse = GetSectionsResponse.newBuilder();

        List<Section> activeSections = sectionService.getActiveSections();
        List<Product> visibleProductsWithActionSection = productService.getAllVisibleProductsByActiveSectionTypes(List.of(SectionType.PRIMARY, SectionType.SECONDARY));
        List<String> visibleProductCodes = visibleProductsWithActionSection.stream().map(Product::getCode).toList();

        List<GetLoanApplicationDto> loanApplicationDtoList = loanOriginationService.getInProgressLoanApplicationsByCif(cif)
            .stream().filter(loanApplicationDto -> visibleProductCodes.contains(loanApplicationDto.getCreditProductCode())).toList();
        List<ProductStatusDto> availableVisibleProducts = onboardingPort.getProductStatus(cif, visibleProductCodes);

        List<solutions.saman.bluebank.Section> finalSections = new ArrayList<>();

        activeSections.forEach(activeSection -> {
            solutions.saman.bluebank.Section.Builder section = solutions.saman.bluebank.Section.newBuilder();
            switch (activeSection.getType()) {
                case BANNER -> initializeBannerSection(activeSection.getTitle(), activeSection.getId(), section, finalSections);
                case PRIMARY, SECONDARY -> {
                    initializeSectionProperties(section, activeSection.getType(), activeSection.getTitle(), activeSection.getId());
                    if (!CollectionUtils.isEmpty(visibleProductsWithActionSection)) {
                        visibleProductsWithActionSection.forEach(visibleProduct -> {
                            if (visibleProduct.isVisibleInLoanList()) {
                                loanApplicationDtoList.stream().filter(loanApplication ->
                                    visibleProduct.getCode().equals(loanApplication.getCreditProductCode())).findFirst().ifPresent(loanApplicationDto ->
                                    section.addItems(SectionItem.newBuilder()
                                        .setLoanApplication(loanApplicationBuilder.buildLoanApplication(loanApplicationDto)).build()));

                            } else if (visibleProduct.isVisibleBanner()) {
                                availableVisibleProducts.stream().filter(product ->
                                        visibleProduct.getCode().equals(product.getCode())).findFirst().ifPresent(availableVisibleProduct -> {
                                    if (loanProductBuilder.buildLoanProduct(availableVisibleProduct, visibleProduct, appVersion).isPresent())
                                        section.addItems((SectionItem.newBuilder()
                                                .setLoanProduct(loanProductBuilder.buildLoanProduct(availableVisibleProduct, visibleProduct, appVersion).get()).build()));
                                });
                            }
                        });
                    }
                    finalSections.add(section.build());
                }
                case LOAN_SUMMARY -> initializeLoanSummarySection(activeSection.getId(), section, finalSections);
            }
        });
        return getSectionsResponse.addAllSections(finalSections).build();
    }

    private void initializeBannerSection(String sectionTitle, Long sectionId, solutions.saman.bluebank.Section.Builder sectionBuilder,
                                         List<solutions.saman.bluebank.Section> finalSections) {
        List<Banner> bannerList = bannerService.getVisibleBannersBySectionId(sectionId);
        if (!CollectionUtils.isEmpty(bannerList)) {
            List<BannerDTO> bannerDTOList = bannerList.stream().map(sectionInquiryMapper::toBannerDTO).toList();
            List<LoanBanner> loanBannerList = bannerDTOList.stream().map(sectionInquiryMapper::toLoanBanner).toList();
            List<SectionItem> sectionItemList = new ArrayList<>();
            loanBannerList.forEach(loanBanner -> sectionItemList.add(SectionItem.newBuilder()
                .setLoanBanner(loanBanner).build()));
            sectionBuilder.addAllItems(sectionItemList);
            initializeSectionProperties(sectionBuilder, SectionType.BANNER, sectionTitle, sectionId);
            finalSections.add(sectionBuilder.build());
        }
    }

    private void initializeLoanSummarySection(Long sectionId, solutions.saman.bluebank.Section.Builder sectionBuilder, List<solutions.saman.bluebank.Section> finalSections) {
        boolean canAccessLoanSummaryOverviewData = bffConfigurationService.
            getGeneralConfig(BFFConfigurationEnum.CAN_ACCESS_LOAN_SUMMARY_OVERVIEW_DATA).getBooleanValue();
        Optional<LoanSummary> loanSummary = Optional.empty();
        if (canAccessLoanSummaryOverviewData) {
            loanSummary = loanSummaryBuilder.buildLoanSummary();
        }
        if (!canAccessLoanSummaryOverviewData || loanSummary.isPresent()) {
            loanSummary.ifPresent(summary -> sectionBuilder.addItems(SectionItem.newBuilder()
                .setLoanSummary(summary)
                .build()));
            initializeSectionProperties(sectionBuilder, SectionType.LOAN_SUMMARY, null, sectionId);
            finalSections.add(sectionBuilder.build());
        }
    }

    private void initializeSectionProperties(solutions.saman.bluebank.Section.Builder sectionBuilder, SectionType sectionType,
                                             String sectionTitle, Long sectionId) {
        //TODO: maybe section code
        switch (sectionType) {
            case BANNER -> {
                sectionBuilder.setSectionType(solutions.saman.bluebank.SectionType.SECTION_TYPE_BANNER);
                sectionBuilder.setId(sectionId.toString());
                sectionBuilder.setTitle(sectionTitle);
            }
            case PRIMARY -> {
                sectionBuilder.setSectionType(solutions.saman.bluebank.SectionType.SECTION_TYPE_PRIMARY);
                sectionBuilder.setId(sectionId.toString());
                sectionBuilder.setTitle(sectionTitle);
            }
            case SECONDARY -> {
                sectionBuilder.setSectionType(solutions.saman.bluebank.SectionType.SECTION_TYPE_SECONDARY);
                sectionBuilder.setId(sectionId.toString());
                sectionBuilder.setTitle(sectionTitle);
            }
            case LOAN_SUMMARY -> {
                sectionBuilder.setSectionType(solutions.saman.bluebank.SectionType.SECTION_TYPE_LOAN_SUMMARY);
                sectionBuilder.setId(sectionId.toString());
            }
        }
    }
}

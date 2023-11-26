package ir.rahgozin.loan.mobilebff.service.sectioninquiry.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.utils.BigDecimalUtils;
import ir.rahgozin.loan.loaninterface.loanorigination.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.loaninterface.loanorigination.port.LoanOriginationService;
import ir.rahgozin.loan.loaninterface.onboarding.dto.ProductStatusDto;
import ir.rahgozin.loan.loaninterface.onboarding.enumeration.ProductAvailabilityStatus;
import ir.rahgozin.loan.loaninterface.onboarding.port.ProductOnboardingPort;
import ir.rahgozin.loan.mobilebff.adapter.loanapplication.LoanApplicationAdapter;
import ir.rahgozin.loan.mobilebff.adapter.loanbanner.LoanBannerAdapter;
import ir.rahgozin.loan.mobilebff.adapter.loanproduct.LoanProductAdapter;
import ir.rahgozin.loan.mobilebff.adapter.loansummary.LoanSummaryAdapter;
import ir.rahgozin.loan.mobilebff.entity.Banner;
import ir.rahgozin.loan.mobilebff.entity.Product;
import ir.rahgozin.loan.mobilebff.model.enumuration.BFFConfigurationEnum;
import ir.rahgozin.loan.mobilebff.model.enumuration.GrayListCheckingType;
import ir.rahgozin.loan.mobilebff.model.enumuration.SectionType;
import ir.rahgozin.loan.mobilebff.entity.Section;
import ir.rahgozin.loan.mobilebff.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.mobilebff.service.app.AppManagementService;
import ir.rahgozin.loan.mobilebff.service.banner.BannerService;
import ir.rahgozin.loan.mobilebff.service.product.ProductService;
import ir.rahgozin.loan.mobilebff.service.productgraylist.ProductGrayListManagementService;
import ir.rahgozin.loan.mobilebff.service.section.SectionService;
import ir.rahgozin.loan.mobilebff.service.sectioninquiry.SectionInquiryService;
import ir.rahgozin.loan.mobilebff.utils.mapping.ProtoMapperUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import solutions.saman.base.RequestContext;
import solutions.saman.bluebank.LoanBanner;
import solutions.saman.bluebank.LoanProduct;
import solutions.saman.bluebank.LoanSummary;
import solutions.saman.bluebank.SectionItem;
import solutions.saman.bluebank.services.GetSectionsResponse;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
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
    final ProductService productService;
    final LoanApplicationAdapter loanApplicationAdapter;
    final LoanProductAdapter loanProductAdapter;
    final AppManagementService appManagementService;
    final LoanSummaryAdapter loanSummaryAdapter;
    final BFFConfigurationService bffConfigurationService;
    final ProductGrayListManagementService productGrayListManagementService;
    final LoanBannerAdapter loanBannerAdapter;


    public GetSectionsResponse sectionInquiry(RequestContext context) {
        String appVersion = appManagementService.getVersionFormatted(context);
        String cif = SecurityUtils.getCif();
        GetSectionsResponse.Builder getSectionsResponse = GetSectionsResponse.newBuilder();

        List<Section> activeSections = sectionService.getActiveSections();
        List<Product> visibleProductsWithActionSection = productService.getAllVisibleProductsByActiveSectionTypes(List.of(SectionType.PRIMARY, SectionType.SECONDARY));
        List<String> visibleProductCodes = visibleProductsWithActionSection.stream().map(Product::getCode).toList();

        List<GetLoanApplicationDto> loanApplicationDtoList = loanOriginationService.getInProgressLoanApplicationsByCif(cif)
            .stream().filter(loanApplicationDto -> visibleProductCodes.contains(loanApplicationDto.getCreditProductCode())).toList();
        List<ProductStatusDto> visibleProductStatusList = onboardingPort.getProductStatus(cif, visibleProductCodes);

        List<solutions.saman.bluebank.Section> finalSections = new ArrayList<>();

        activeSections.forEach(activeSection -> {
            solutions.saman.bluebank.Section.Builder section = solutions.saman.bluebank.Section.newBuilder();
            switch (activeSection.getType()) {
                case BANNER -> initializeBannerSection(activeSection.getTitle(), activeSection.getId(), section, finalSections);
                case PRIMARY, SECONDARY -> {
                    initializeSectionProperties(section, activeSection.getType(), activeSection.getTitle(), activeSection.getId());
                    if (!CollectionUtils.isEmpty(visibleProductsWithActionSection)) {
                        visibleProductsWithActionSection.forEach(visibleProduct -> {
                            //todo change visibleInLoanList field name
                            if (visibleProduct.isVisibleInLoanList()) {
                                loanApplicationDtoList.stream().filter(loanApplication ->
                                    visibleProduct.getCode().equals(loanApplication.getCreditProductCode())).findFirst().ifPresent(loanApplicationDto ->
                                    section.addItems(SectionItem.newBuilder()
                                        .setLoanApplication(loanApplicationAdapter.adaptLoanApplication(loanApplicationDto, activeSection.getType())).build()));

                            } else if (visibleProduct.isVisibleBanner()) {
                                visibleProductStatusList.stream().filter(product ->
                                    visibleProduct.getCode().equals(product.getCode())).findFirst()
                                        .ifPresent(availableVisibleProduct -> {
                                            LoanProduct loanProduct;
                                            if (isWhiteList(availableVisibleProduct)) {
                                                loanProduct = isUpdateNeeded(appVersion, visibleProduct.getMinSupportedVersion())
                                                        ? loanProductAdapter.adaptUpdateRequiredLoanProduct(availableVisibleProduct, visibleProduct)
                                                        : loanProductAdapter.adaptWhiteListLoanProduct(availableVisibleProduct, visibleProduct);
                                                section.addItems((SectionItem.newBuilder().setLoanProduct(loanProduct).build()));
                                            } else if (isGrayList(visibleProduct, availableVisibleProduct, cif)) {
                                                loanProduct = isUpdateNeeded(appVersion, visibleProduct.getMinSupportedVersion())
                                                        ? loanProductAdapter.adaptUpdateRequiredLoanProduct(availableVisibleProduct, visibleProduct)
                                                        : loanProductAdapter.adaptGrayListLoanProduct(availableVisibleProduct, visibleProduct);
                                                section.addItems((SectionItem.newBuilder().setLoanProduct(loanProduct).build()));
                                        }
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


    private boolean isWhiteList(ProductStatusDto availableVisibleProduct) {
        if (availableVisibleProduct.getProductStatus() == ProductAvailabilityStatus.NOT_AVAILABLE) {
            return false;
        }
        return BigDecimalUtils.isGreaterThan(availableVisibleProduct.getMaxAmount(), BigDecimal.ZERO);
    }

    private boolean isGrayList(Product visibleProduct, ProductStatusDto availableVisibleProduct, String cif) {
        if (visibleProduct.getSectionItem().getSection().getType() == SectionType.PRIMARY
                && availableVisibleProduct.getProductStatus() == ProductAvailabilityStatus.AVAILABLE) {
            return false;
        }

        if (visibleProduct.getSectionItem().getSection().getType() == SectionType.SECONDARY
                && BigDecimalUtils.isZero(availableVisibleProduct.getMaxAmount())
                && availableVisibleProduct.getIsAssigned()) {
            return false;
        }

        return visibleProduct.getGrayListCheckingType().equals(GrayListCheckingType.NONE)
                || (visibleProduct.getGrayListCheckingType().equals(GrayListCheckingType.INTERNAL_LIST)
                && productGrayListManagementService.getGrayListedProductCodesByCif(cif).contains(visibleProduct.getCode()));
    }

    private void initializeBannerSection(String sectionTitle, Long sectionId, solutions.saman.bluebank.Section.Builder sectionBuilder,
                                         List<solutions.saman.bluebank.Section> finalSections) {
        List<Banner> bannerList = bannerService.getVisibleBannersBySectionId(sectionId);
        if (!CollectionUtils.isEmpty(bannerList)) {
            List<LoanBanner> loanBannerList =  loanBannerAdapter.adaptLoanBanners(bannerList);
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
            loanSummary = loanSummaryAdapter.adaptLoanSummary();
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

    private boolean isUpdateNeeded(String appVersion, String minRequiredVersion) {
        if (Objects.isNull(minRequiredVersion)) {
            return false;
        }
        List<String> appVersionParts = List.of(appVersion.split("\\."));
        List<String> minRequiredVersionParts = List.of(minRequiredVersion.split("\\."));
        return (Integer.parseInt(appVersionParts.get(0)) < Integer.parseInt(minRequiredVersionParts.get(0))) || (Integer.parseInt(appVersionParts.get(1)) < Integer.parseInt(minRequiredVersionParts.get(1)));
    }

}

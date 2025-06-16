package ir.rahgozin.loan.retail.service.sectioninquiry.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.retail.adapter.loanapplication.LoanApplicationAdapter;
import ir.rahgozin.loan.retail.adapter.loanbanner.LoanBannerAdapter;
import ir.rahgozin.loan.retail.adapter.loanguarantee.LoanGuaranteeAdapter;
import ir.rahgozin.loan.retail.adapter.loanproduct.LoanProductAdapter;
import ir.rahgozin.loan.retail.adapter.loansummary.LoanSummaryAdapter;
import ir.rahgozin.loan.retail.client.loanonboarding.ProductOnboardingFeignHandler;
import ir.rahgozin.loan.retail.client.loanorigination.LoanOriginationFeignHandler;
import ir.rahgozin.loan.retail.model.dto.GetLoanApplicationDto;
import ir.rahgozin.loan.retail.model.dto.LoanGuaranteeRequestDTO;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.SectionType;
import ir.rahgozin.loan.retail.repository.bffconfiguration.banner.entity.Banner;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.repository.section.entity.Section;
import ir.rahgozin.loan.retail.service.app.AppManagementService;
import ir.rahgozin.loan.retail.service.banner.BannerService;
import ir.rahgozin.loan.retail.service.configuration.BFFConfigurationService;
import ir.rahgozin.loan.retail.service.loanapplication.LoanApplicationValidationService;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.service.product.ProductStatusService;
import ir.rahgozin.loan.retail.service.productgraylist.ProductGrayListManagementService;
import ir.rahgozin.loan.retail.service.section.SectionService;
import ir.rahgozin.loan.retail.service.sectioninquiry.SectionInquiryService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import solutions.saman.base.RequestContext;
import solutions.saman.bluebank.*;
import solutions.saman.bluebank.services.GetSectionsResponse;

import java.util.*;
import java.util.stream.Collectors;


@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SectionInquiryServiceImpl implements SectionInquiryService {
    final LoanOriginationFeignHandler loanOriginationFeignHandler;
    final ProductOnboardingFeignHandler productOnboardingFeignHandler;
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
    final ProductStatusService productStatusService;
    final LoanApplicationValidationService loanApplicationValidationService;
    final LoanGuaranteeAdapter loanGuaranteeAdapter;

    public GetSectionsResponse sectionInquiry(RequestContext context) {
        String appVersion = appManagementService.getVersionFormatted(context);
        String cif = SecurityUtils.getCif();
        GetSectionsResponse.Builder getSectionsResponse = GetSectionsResponse.newBuilder();

        List<Section> activeSections = sectionService.getActiveSections();
        List<Product> activeVisibleProducts = productService.getAllVisibleProductsByActiveSectionTypes(List.of(SectionType.PRIMARY, SectionType.SECONDARY));
        Map<Long, List<Product>> activeProductsBySection = activeVisibleProducts.stream()
            .collect(Collectors.groupingBy(product -> product.getSectionItem().getSection().getId()));

        List<String> activeVisibleProductCodes = activeVisibleProducts.stream().map(Product::getCode).toList();

        List<GetLoanApplicationDto> loanApplicationDtoList = loanOriginationFeignHandler.getInProgressLoanApplicationsByCif(cif).stream()
            .filter(loanApplicationValidationService::hasValidStatus)
            .filter(loanApplicationDto -> activeVisibleProductCodes.contains(loanApplicationDto.getCreditProductCode())).toList();

        List<ProductStatusDto> visibleProductStatusList = productOnboardingFeignHandler.getEligibleProductStatus(cif, activeVisibleProductCodes);

        List<solutions.saman.bluebank.Section> finalSections = new ArrayList<>();

        activeSections.forEach(activeSection -> {
            solutions.saman.bluebank.Section.Builder section = solutions.saman.bluebank.Section.newBuilder();
            switch (activeSection.getType()) {
                case BANNER -> initializeBannerSection(activeSection.getTitle(), activeSection.getId(), section, finalSections);
                case PRIMARY, SECONDARY -> {
                    initializeSectionProperties(section, activeSection.getType(), activeSection.getTitle(), activeSection.getId());
                    if (!CollectionUtils.isEmpty(activeProductsBySection.get(activeSection.getId()))) {
                        activeProductsBySection.get(activeSection.getId()).forEach(visibleProduct -> {
                            Optional<GetLoanApplicationDto> visibleLoanApplicationDto = loanApplicationDtoList.stream()
                                .filter(loanApplication -> visibleProduct.getCode().equals(loanApplication.getCreditProductCode()))
                                .filter(loanApplication -> visibleProduct.isVisibleInLoanList())
                                .findFirst();
                            if (visibleLoanApplicationDto.isPresent()) {
                                section.addItems(SectionItem.newBuilder().setLoanApplication(loanApplicationAdapter
                                    .adaptLoanApplication(visibleLoanApplicationDto.get(), activeSection.getType())).build());
                            } else if (visibleProduct.isVisibleBanner()) {
                                visibleProductStatusList.stream().filter(product ->
                                        visibleProduct.getCode().equals(product.getCode())).findFirst()
                                    .ifPresent(availableVisibleProduct -> {
                                        LoanProduct loanProduct;
                                        if (productStatusService.isWhiteList(availableVisibleProduct)) {
                                            loanProduct = isUpdateNeeded(appVersion, visibleProduct.getMinSupportedVersion())
                                                ? loanProductAdapter.adaptUpdateRequiredLoanProduct(availableVisibleProduct, visibleProduct)
                                                : loanProductAdapter.adaptWhiteListLoanProduct(availableVisibleProduct, visibleProduct);
                                            section.addItems((SectionItem.newBuilder().setLoanProduct(loanProduct).build()));
                                        } else if (productGrayListManagementService.isGrayList(visibleProduct, availableVisibleProduct, cif)) {
                                            loanProduct = isUpdateNeeded(appVersion, visibleProduct.getMinSupportedVersion())
                                                ? loanProductAdapter.adaptUpdateRequiredLoanProduct(availableVisibleProduct, visibleProduct)
                                                : loanProductAdapter.adaptGrayListLoanProduct(availableVisibleProduct, visibleProduct);
                                            section.addItems((SectionItem.newBuilder().setLoanProduct(loanProduct).build()));
                                        }
                                    });
                            }
                        });
                    }
                    if (!CollectionUtils.isEmpty(section.getItemsList())) {
                        finalSections.add(section.build());
                    }
                }
                case LOAN_SUMMARY -> initializeLoanSummarySection(activeSection.getId(), section, finalSections);
                case GUARANTEE -> initializeGuaranteeSection(activeSection, section, appVersion, activeVisibleProducts, finalSections);
            }
        });
        return getSectionsResponse.addAllSections(finalSections).build();
    }

    private void initializeGuaranteeSection(Section activeSection, solutions.saman.bluebank.Section.Builder sectionBuilder, String appVersion,
                                            List<Product> activeVisibleProducts, List<solutions.saman.bluebank.Section> finalSections) {
        List<LoanGuaranteeRequestDTO> guaranteeRequests = loanOriginationFeignHandler.getLoanGuaranteeRequests();
        log.info("{} guarantee requests fetched from loan", guaranteeRequests.size());
        if (!CollectionUtils.isEmpty(guaranteeRequests)) {

            boolean updateBannerRequired = isUpdateBannerInGuaranteeSectionRequired(appVersion, activeVisibleProducts, guaranteeRequests);

            if (updateBannerRequired) {
                initializeSectionProperties(sectionBuilder, SectionType.BANNER, activeSection.getTitle(), activeSection.getId());
                setUpdateRequiredBanner(activeSection, sectionBuilder);
            } else {
                initializeSectionProperties(sectionBuilder, activeSection.getType(), activeSection.getTitle(), activeSection.getId());

                guaranteeRequests.forEach(loanGuaranteeRequestDTO -> {
                    LoanGuarantee loanGuarantee = loanGuaranteeAdapter.adaptLoanGuaranteeRequest(loanGuaranteeRequestDTO);
                    SectionItem.Builder guarantee = SectionItem.newBuilder().setGuarantee(loanGuarantee);
                    sectionBuilder.addItems(guarantee);
                });
            }
            finalSections.add(sectionBuilder.build());
        }
    }

    private void setUpdateRequiredBanner(Section activeSection, solutions.saman.bluebank.Section.Builder sectionBuilder) {
        List<Banner> bannerList = bannerService.getVisibleBannersBySectionId(activeSection.getId());
        if (!CollectionUtils.isEmpty(bannerList)) {
            List<LoanBanner> loanBannerList = loanBannerAdapter.adaptLoanBanners(bannerList);
            List<SectionItem> sectionItemList = new ArrayList<>();
            loanBannerList.forEach(loanBanner -> sectionItemList.add(SectionItem.newBuilder()
                .setLoanBanner(loanBanner).build()));
            sectionBuilder.addAllItems(sectionItemList);
        }
    }

    private boolean isUpdateBannerInGuaranteeSectionRequired(String appVersion, List<Product> activeVisibleProducts, List<LoanGuaranteeRequestDTO> guaranteeRequests) {
        return guaranteeRequests.stream()
            .anyMatch(guaranteeRequest ->
                activeVisibleProducts.stream().anyMatch(product ->
                    product.getCode().equals(guaranteeRequest.getProductCode()) &&
                        isUpdateNeeded(appVersion, product.getMinSupportedVersion()))
            );
    }

    private void initializeBannerSection(String sectionTitle, Long sectionId, solutions.saman.bluebank.Section.Builder sectionBuilder,
                                         List<solutions.saman.bluebank.Section> finalSections) {
        List<Banner> bannerList = bannerService.getVisibleBannersBySectionId(sectionId);
        if (!CollectionUtils.isEmpty(bannerList)) {
            List<LoanBanner> loanBannerList = loanBannerAdapter.adaptLoanBanners(bannerList);
            List<SectionItem> sectionItemList = new ArrayList<>();
            loanBannerList.forEach(loanBanner -> sectionItemList.add(SectionItem.newBuilder()
                .setLoanBanner(loanBanner).build()));
            sectionBuilder.addAllItems(sectionItemList);
            initializeSectionProperties(sectionBuilder, SectionType.BANNER, sectionTitle, sectionId);
            finalSections.add(sectionBuilder.build());
        }
    }

    private void initializeLoanSummarySection(Long sectionId, solutions.saman.bluebank.Section.Builder sectionBuilder, List<solutions.saman.bluebank.Section> finalSections) {
        Optional<LoanSummary> loanSummary = loanSummaryAdapter.adaptLoanSummary();
        if (loanSummary.isPresent()) {
            sectionBuilder.addItems(SectionItem.newBuilder().setLoanSummary(loanSummary.get()));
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
                if (sectionTitle != null) {
                    sectionBuilder.setTitle(sectionTitle);
                }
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
            case GUARANTEE -> {
                sectionBuilder.setSectionType(solutions.saman.bluebank.SectionType.SECTION_TYPE_LOAN_GUARANTEE);
                sectionBuilder.setId(sectionId.toString());
                sectionBuilder.setTitle(sectionTitle);
            }
        }
    }

    private boolean isUpdateNeeded(String appVersion, String minRequiredVersion) {
        if (Objects.isNull(minRequiredVersion)) {
            return false;
        }
        List<String> appVersionParts = List.of(appVersion.split("\\."));
        List<String> minRequiredVersionParts = List.of(minRequiredVersion.split("\\."));

        // Ensure both lists have the same number of parts to avoid potential index out-of-bounds exceptions
        if (appVersionParts.size() != minRequiredVersionParts.size()) {
            throw new IllegalArgumentException("App version and min required version lists must have the same length");
        }

        // Iterate through each version part, comparing them in order
        for (int i = 0; i < appVersionParts.size(); i++) {
            int appPart = Integer.parseInt(appVersionParts.get(i));
            int minPart = Integer.parseInt(minRequiredVersionParts.get(i));

            // App version part is greater than the minimum required part: it's supported
            if (appPart > minPart) {
                return false;
            } else if (appPart < minPart) {
                // App version part is less than the minimum required part: it's not supported
                return true;
            }
            // If parts are equal, continue comparing next parts
        }
        // All parts compared equally: app version is exactly the minimum required version
        return false;
    }

}

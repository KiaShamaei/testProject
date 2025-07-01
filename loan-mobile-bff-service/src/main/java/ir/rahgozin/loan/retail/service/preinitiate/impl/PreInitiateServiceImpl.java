package ir.rahgozin.loan.retail.service.preinitiate.impl;

import ir.rahgozin.common.tokenmanager.SecurityUtils;
import ir.rahgozin.loan.common.exception.ExceptionsErrorCodeEnum;
import ir.rahgozin.loan.common.exception.LoanGeneralException;
import ir.rahgozin.loan.retail.client.creditengine.CreditEngineFeignHandlerImpl;
import ir.rahgozin.loan.retail.client.creditengine.model.CreditEngineCustomerActionDto;
import ir.rahgozin.loan.retail.client.loanonboarding.ProductOnboardingFeignHandler;
import ir.rahgozin.loan.retail.infrastructure.exception.MobileExceptionErrorCodeEnum;
import ir.rahgozin.loan.retail.infrastructure.utils.BffSystemConfig;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtil;
import ir.rahgozin.loan.retail.model.dto.ProductStatusDto;
import ir.rahgozin.loan.retail.model.enumuration.HintKey;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.service.hint.HintManagementService;
import ir.rahgozin.loan.retail.service.hint.dto.HintProductFilterDto;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapper;
import ir.rahgozin.loan.retail.service.preinitiate.PreInitiateService;
import ir.rahgozin.loan.retail.service.preinitiate.mapper.PreInitiateServiceMapper;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.service.product.ProductStatusService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import solutions.saman.bluebank.LoanApplicationPreInitiate;
import solutions.saman.bluebank.services.LoanApplicationPreInitiateRequest;
import solutions.saman.bluebank.services.LoanApplicationPreInitiateResponse;

import java.util.List;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PreInitiateServiceImpl implements PreInitiateService {
    final CreditEngineFeignHandlerImpl creditEngineFeignHandler;
    final ProductService productService;
    final ProductStatusService productStatusService;
    final PreInitiateServiceMapper preInitiateServiceMapper;
    final ProductOnboardingFeignHandler productOnboardingFeignHandler;
    final HintManagementService hintManagementService;
    final HintMapper hintMapper;
    final ProtoMapperUtil protoMapperUtil;
    final BffSystemConfig bffSystemConfig;

    @Override
    public LoanApplicationPreInitiateResponse preInitiate(LoanApplicationPreInitiateRequest request) {
        Product product = productService.getByCode(request.getLoanApplicationPreInitiateQuery().getLoanProductId());
        String cif = SecurityUtils.getCif();

        ProductStatusDto productStatusDto = getProductStatusDto(product.getCode(), cif);
        log.info("product status fetched, available amount for product {} and cif {} is {}", productStatusDto.getCode(), cif, productStatusDto.getMaxAmount());

        validateAccessAndProduct(productStatusDto, product, cif);

        List<CreditEngineCustomerActionDto> customerActions = creditEngineFeignHandler.getCustomerActions(cif, product.getCode(), productStatusDto.getMaxAmount());
        log.info("{} customer actions fetched from credit engine, product: {}, cif: {}", customerActions.size(), product.getCode(), cif);

        LoanApplicationPreInitiate.Builder loanApplicationPreinitiateBuilder = LoanApplicationPreInitiate.newBuilder();

        customerActions.forEach(customerActionDto -> loanApplicationPreinitiateBuilder.addActions(preInitiateServiceMapper.mapCustomerActionDto(customerActionDto, bffSystemConfig.getLoanApplicationActionsDatePattern())));

        setHints(productStatusDto, loanApplicationPreinitiateBuilder);

        loanApplicationPreinitiateBuilder.setTitle(productStatusDto.getName());

        loanApplicationPreinitiateBuilder.setAvailableAmount(protoMapperUtil.mapAmount(productStatusDto.getMaxAmount()));

        return LoanApplicationPreInitiateResponse.newBuilder()
                .setLoanApplicationPreInitiate(loanApplicationPreinitiateBuilder)
                .setContext(protoMapperUtil.buildResponseContext(request.getContext().getRequestId()))
                .build();
    }

    private void setHints(ProductStatusDto productStatusDto, LoanApplicationPreInitiate.Builder loanApplicationPreinitiateBuilder) {
        boolean isWhiteList = productStatusService.isWhiteList(productStatusDto);
        HintProductFilterDto hintProductFilterDto = HintProductFilterDto.builder()
                .isGrayList(!isWhiteList)
                .isWhiteList(isWhiteList)
                .productCode(productStatusDto.getCode())
                .build();
        List<Hint> hints = hintManagementService.getHintsByProductFilterAndKeysInAndPagesIn(hintProductFilterDto, List.of(HintKey.PRE_INITIATE_DESC), List.of(Hint.Page.PRE_INITIATE_PAGE));
        log.info("{} hints fetched for pre-initiate page, hint keys are {}", hints.size(), hints.stream().map(Hint::getKey).toList());
        hints.forEach(hint -> loanApplicationPreinitiateBuilder.addHints(hintMapper.mapLoanHint(hint)));
    }

    private ProductStatusDto getProductStatusDto(String productCode, String cif) {
        return productOnboardingFeignHandler.getEligibleProductStatus(cif, List.of(productCode))
                .stream().findFirst().orElseThrow(() -> new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_ENTITY_NOT_FOUND));
    }

    private void validateAccessAndProduct(ProductStatusDto productStatusDto, Product product, String cif) {
        boolean isWhiteList = productStatusService.isWhiteList(productStatusDto);
        if (!product.isHasPreInitiate() || !isWhiteList) {
            log.info("product {} doesn't support pre-initiate or user is not white list, cif {}, is white list: {}, has pre-initiate: {}", product, cif, isWhiteList, product.isHasPreInitiate());
            throw new LoanGeneralException(MobileExceptionErrorCodeEnum.ERROR_PRE_INITIATE_IS_NOT_SUPPORTED);
        }

        List<String> visibleProductCodes = productService.getVisibleBannerProductCodes().stream().map(Product::getCode).toList();
        if (!visibleProductCodes.contains(productStatusDto.getCode())) {
            log.error("product with code {} is not accessible for cif {}", productStatusDto.getCode(), cif);
            throw new LoanGeneralException(ExceptionsErrorCodeEnum.ERROR_NOT_AUTHORIZED);
        }
        productOnboardingFeignHandler.validateProduct(productStatusDto.getCode(), cif);
    }
}

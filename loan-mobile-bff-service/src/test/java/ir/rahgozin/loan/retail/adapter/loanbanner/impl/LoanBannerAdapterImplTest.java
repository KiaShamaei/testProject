package ir.rahgozin.loan.retail.adapter.loanbanner.impl;

import ir.rahgozin.loan.retail.adapter.creditstate.impl.ProductCreditStateAdapterImpl;
import ir.rahgozin.loan.retail.adapter.creditstate.mapper.ProductCreditStateMapperImpl;
import ir.rahgozin.loan.retail.adapter.loan.mapper.LoanMapperImpl;
import ir.rahgozin.loan.retail.adapter.loanbanner.LoanBannerAdapter;
import ir.rahgozin.loan.retail.adapter.loanbanner.mapper.LoanBannerMapperImpl;
import ir.rahgozin.loan.retail.base.BaseUnitTest;
import ir.rahgozin.loan.retail.infrastructure.utils.GlobalAppInfo;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
import ir.rahgozin.loan.retail.infrastructure.utils.mapping.ProtoMapperUtilImpl;
import ir.rahgozin.loan.retail.repository.bffconfiguration.banner.entity.Banner;
import ir.rahgozin.loan.retail.repository.hint.HintProfileRepository;
import ir.rahgozin.loan.retail.repository.hint.HintRepository;
import ir.rahgozin.loan.retail.service.hint.impl.HintProfileServiceImpl;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapper;
import ir.rahgozin.loan.retail.service.hint.mapper.HintMapperImpl;
import ir.rahgozin.loan.retail.service.product.ProductService;
import ir.rahgozin.loan.retail.service.sectioninquiry.model.BannerDTO;
import ir.rahgozin.loan.retail.utils.mockhandler.BannerAlertMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.BannerMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.ImageAssetFactoryMockHandler;
import ir.rahgozin.loan.retail.utils.mockhandler.ProductMockHandler;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import solutions.saman.bluebank.LoanBanner;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@FieldDefaults(level = AccessLevel.PRIVATE)
@SpringJUnitConfig({ProductCreditStateAdapterImpl.class,
        ImageAssetFactoryMockHandler.class,
        ProductMockHandler.class,
        LoanMapperImpl.class,
        LoanBannerAdapterImpl.class,
        ProtoMapperUtilImpl.class,
        BannerAlertMockHandler.class,
        ProductCreditStateMapperImpl.class,
        LoanBannerMapperImpl.class,
        BannerMockHandler.class,
        HintProfileServiceImpl.class,
        HintMapperImpl.class,
})
class LoanBannerAdapterImplTest extends BaseUnitTest {
    @Autowired
    LoanBannerAdapter loanBannerAdapter;
    @Autowired
    ImageAssetFactoryMockHandler imageAssetFactoryMockHandler;
    @Autowired
    BannerMockHandler bannerMockHandler;
    @Autowired
    HintMapper hintMapper;
    @MockBean
    ImageAssetFactory imageAssetFactory;
    @MockBean
    GlobalAppInfo globalAppInfo;
    @MockBean
    ProductService productService;
    @MockBean
    HintProfileRepository hintProfileRepository;
    @MockBean
    HintRepository hintRepository;

    @BeforeEach
    void setUp() {
        when(imageAssetFactory.createImagePath(any(String.class), any(String.class)))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
        when(imageAssetFactory.createIconPath(anyString()))
                .thenReturn(imageAssetFactoryMockHandler.mockImageAsset());
    }

    @Test
    void givenBannerList_whenBannerIsValid_thenTheResponseBannerDetailsSetCorrectly() {
        List<Banner> bannerList = bannerMockHandler.mockBanners();
        List<LoanBanner> loanBanners = loanBannerAdapter.adaptLoanBanners(bannerList);
        assertEquals(bannerList.size(), loanBanners.size());
        assertEquals(bannerList.get(0).getTitle(), loanBanners.get(0).getTitle());
        assertEquals(bannerList.get(0).getDeepLink(), loanBanners.get(0).getLink().getAbsoluteString());
    }

    @Test
    void adaptLoanBanner() {
        BannerDTO bannerDTO = bannerMockHandler.mockBannerDto();
        LoanBanner loanBanner = loanBannerAdapter.adaptLoanBanner(bannerDTO);
        assertEquals(bannerDTO.getTitle(), loanBanner.getTitle());
        assertEquals(bannerDTO.getDeepLink(), loanBanner.getLink().getAbsoluteString());
    }
}
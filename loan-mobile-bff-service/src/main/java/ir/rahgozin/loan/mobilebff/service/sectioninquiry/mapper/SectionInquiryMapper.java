package ir.rahgozin.loan.mobilebff.service.sectioninquiry.mapper;

import ir.rahgozin.loan.mobilebff.model.banner.Banner;
import ir.rahgozin.loan.mobilebff.service.sectioninquiry.model.BannerDTO;
import ir.rahgozin.loan.mobilebff.utils.ImageAssetFactory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import solutions.saman.base.URI;
import solutions.saman.bluebank.LoanApplication;
import solutions.saman.bluebank.LoanBanner;
import solutions.saman.bluebank.LoanProduct;

@Mapper(componentModel = "spring", uses = ImageAssetFactory.class, imports = URI.class)
public interface SectionInquiryMapper {
    BannerDTO toBannerDTO(Banner banner);

    @Mapping(target = "icon", source = "bannerDTO.iconPath", qualifiedByName = "generateBannerImage")
    @Mapping(target = "backgroundImage", source = "bannerDTO.imagPath", qualifiedByName = "generateBannerImage")
    @Mapping(target = "link", expression = "java(URI.newBuilder().setAbsoluteString(bannerDTO.getDeepLink()).build())")
    LoanBanner toLoanBanner(BannerDTO bannerDTO);

    LoanProduct toLoanProduct(BannerDTO bannerDTO);

    LoanApplication toLoanApplication(BannerDTO bannerDTO);
}

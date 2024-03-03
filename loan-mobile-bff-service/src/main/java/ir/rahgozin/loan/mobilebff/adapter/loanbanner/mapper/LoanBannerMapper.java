package ir.rahgozin.loan.mobilebff.adapter.loanbanner.mapper;

import ir.rahgozin.loan.mobilebff.infrastructure.config.MapstructConfig;
import ir.rahgozin.loan.mobilebff.repository.bffconfiguration.banner.entity.Banner;
import ir.rahgozin.loan.mobilebff.service.sectioninquiry.model.BannerDTO;
import ir.rahgozin.loan.mobilebff.infrastructure.utils.ImageAssetFactory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.beans.factory.annotation.Autowired;
import solutions.saman.base.URI;
import solutions.saman.bluebank.LoanBanner;

@Mapper(config = MapstructConfig.class, imports = URI.class)
public abstract class LoanBannerMapper {
    @Autowired
    protected ImageAssetFactory imageAssetFactory;

    public abstract BannerDTO toBannerDTO(Banner banner);

    public abstract BannerDTO.BackgroundType toBannerDTOBackgroundType(Banner.BackgroundType backgroundType);

    @Mapping(target = "title", source = "bannerDTO.title")
    @Mapping(target = "icon", expression = "java(imageAssetFactory.createIconPath(bannerDTO.getIconPath()))")
    @Mapping(target = "link", expression = "java(URI.newBuilder().setAbsoluteString(bannerDTO.getDeepLink()).build())")
    public abstract LoanBanner toLoanBanner(BannerDTO bannerDTO);

}

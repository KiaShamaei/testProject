package ir.rahgozin.loan.retail.adapter.loanbanner.mapper;

import ir.rahgozin.loan.retail.infrastructure.config.MapstructConfig;
import ir.rahgozin.loan.retail.repository.bffconfiguration.banner.entity.Banner;
import ir.rahgozin.loan.retail.service.sectioninquiry.model.BannerDTO;
import ir.rahgozin.loan.retail.infrastructure.utils.ImageAssetFactory;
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

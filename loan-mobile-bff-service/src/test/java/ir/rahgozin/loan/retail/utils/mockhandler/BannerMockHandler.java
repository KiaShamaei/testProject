package ir.rahgozin.loan.retail.utils.mockhandler;

import ir.rahgozin.loan.retail.repository.bffconfiguration.banner.entity.Banner;
import ir.rahgozin.loan.retail.repository.section.entity.SectionItem;
import ir.rahgozin.loan.retail.service.sectioninquiry.model.BannerDTO;
import ir.rahgozin.loan.retail.service.sectioninquiry.model.BannerDTO.BackgroundType;
import org.springframework.context.annotation.Profile;

import java.util.ArrayList;
import java.util.List;

@Profile("test")
public class BannerMockHandler {
    public List<Banner> mockBanners() {
        List<Banner> banners = new ArrayList<>();
        Banner banner = new Banner();
        banner.setId(1L);
        banner.setTitle("مسیر اعتباری شما در بلو");
        banner.setDeepLink("https://blubank.sb24.ir/");
        banner.setIconPath("banner");
        banner.setBackgroundType(Banner.BackgroundType.GRADIENT);
        banner.setBackgroundValue("rgba(0.48,0.43,0.73,1), rgba(0.39,0.34,0.69,1),");
        banners.add(banner);
        return banners;
    }

    public BannerDTO mockBannerDto() {
        BannerDTO bannerDTO = new BannerDTO();
        bannerDTO.setTitle("مسیر اعتباری شما در بلو");
        bannerDTO.setDeepLink("https://blubank.sb24.ir/");
        bannerDTO.setBackgroundType(BackgroundType.IMAGE);
        bannerDTO.setBackgroundValue("rgba(0.48,0.43,0.73,1), rgba(0.39,0.34,0.69,1),");
        bannerDTO.setIconPath("banner");
        return bannerDTO;
    }

    public static Banner mockUpdateBanners() {
        Banner banner = new Banner();
        banner.setTitle("update title");
        banner.setDeepLink("blubank://app/navigate?page=settings/update");
        banner.setIconPath("rocket");
        banner.setBackgroundType(Banner.BackgroundType.GRADIENT);
        banner.setBackgroundValue("rgba(0.306,0.569,0.902,1), rgba(0.188,0.498,0.886,1)");
        banner.setSectionItem(new SectionItem());
        return banner;
    }
}

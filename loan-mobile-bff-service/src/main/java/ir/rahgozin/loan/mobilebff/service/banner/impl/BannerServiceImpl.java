package ir.rahgozin.loan.mobilebff.service.banner.impl;

import ir.rahgozin.loan.mobilebff.infrastructure.config.cacheconfig.BannerCacheConfig;
import ir.rahgozin.loan.mobilebff.repository.bffconfiguration.banner.entity.Banner;
import ir.rahgozin.loan.mobilebff.repository.bffconfiguration.banner.BannerRepository;
import ir.rahgozin.loan.mobilebff.service.banner.BannerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BannerServiceImpl implements BannerService {

    final BannerRepository bannerRepository;

    @Override
    @Cacheable(value = BannerCacheConfig.BANNER_LISTS, key = "#sectionId")
    public List<Banner> getVisibleBannersBySectionId(Long sectionId) {
        return bannerRepository.findAllByVisibleSectionItem(sectionId);
    }

}

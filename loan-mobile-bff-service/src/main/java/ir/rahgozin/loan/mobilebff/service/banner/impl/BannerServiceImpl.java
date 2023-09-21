package ir.rahgozin.loan.mobilebff.service.banner.impl;

import ir.rahgozin.loan.mobilebff.model.banner.Banner;
import ir.rahgozin.loan.mobilebff.model.banner.repository.BannerRepository;
import ir.rahgozin.loan.mobilebff.service.banner.BannerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Log4j2
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BannerServiceImpl implements BannerService {

    final BannerRepository bannerRepository;

    @Override
    public List<Banner> getVisibleBannersBySectionId(Long sectionId) {
        return bannerRepository.findAllByVisibleSectionItem(sectionId);
    }

}

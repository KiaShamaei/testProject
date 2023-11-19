package ir.rahgozin.loan.mobilebff.adapter.loanbanner.impl;

import com.google.protobuf.DoubleValue;
import ir.rahgozin.loan.mobilebff.entity.Banner;
import ir.rahgozin.loan.mobilebff.adapter.loanbanner.LoanBannerAdapter;
import ir.rahgozin.loan.mobilebff.adapter.loanbanner.mapper.LoanBannerMapper;
import ir.rahgozin.loan.mobilebff.service.sectioninquiry.model.BannerDTO;
import ir.rahgozin.loan.mobilebff.utils.ImageAssetFactory;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import solutions.saman.bluebank.LoanBanner;
import solutions.saman.presentation.*;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Log4j2
@RequiredArgsConstructor
@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanBannerAdapterImpl implements LoanBannerAdapter {
    static final String RGBA_PATTERN = "rgba\\((-?\\d*\\.?\\d+),\\s*(-?\\d*\\.?\\d+),\\s*(-?\\d*\\.?\\d+),\\s*([01](\\.\\d+)?)\\)";
    static final String ICON_NAME = "icon";
    static final String BANNER_NAME = "banner";
    static Pattern pattern;
    final LoanBannerMapper loanBannerMapper;
    final ImageAssetFactory imageAssetFactory;

    @PostConstruct
    public void initializePattern() {
        pattern = Pattern.compile(RGBA_PATTERN);
    }

    public List<LoanBanner> adaptLoanBanners(List<Banner> bannerList) {
        List<BannerDTO> bannerDTOList = bannerList.stream().map(loanBannerMapper::toBannerDTO).toList();
        List<LoanBanner> loanBannerList = bannerDTOList.stream().map(bannerDTO -> {
            LoanBanner loanBanner = loanBannerMapper.toLoanBanner(bannerDTO, ICON_NAME);
            return loanBanner.toBuilder().setBackground(buildBackground(bannerDTO)).build();
        }).toList();
        return loanBannerList;
    }

    @Override
    public LoanBanner adaptLoanBanner(BannerDTO bannerDTO) {
        LoanBanner loanBanner = loanBannerMapper.toLoanBanner(bannerDTO, ICON_NAME);
        return loanBanner.toBuilder().setBackground(buildBackground(bannerDTO)).build();
    }

    private Background buildBackground(BannerDTO bannerDTO) {
        Background.Builder backgroundBuilder = Background.newBuilder();
        switch (bannerDTO.getBackgroundType()) {
            case IMAGE -> backgroundBuilder.setImage(imageAssetFactory.generateBannerOrIconImage(bannerDTO.getBackgroundValue(), BANNER_NAME));
            case GRADIENT -> initializeBackgroundGradient(bannerDTO.getBackgroundValue(), backgroundBuilder);
        }
        return backgroundBuilder.build();
    }

    private void initializeBackgroundGradient(String backgroundValue, Background.Builder backgroundBuilder) {
        Gradient.Builder gradientBuilder = Gradient.newBuilder();
        Matcher matcher = pattern.matcher(backgroundValue);
        while (matcher.find()) {
            float red = Float.parseFloat(matcher.group(1));
            float green = Float.parseFloat(matcher.group(2));
            float blue = Float.parseFloat(matcher.group(3));
            float alpha = Float.parseFloat(matcher.group(4));
//            TODO: handle light and dark mode
            Color color = Color.newBuilder().setRgbaScheme(ColorRGBAScheme.newBuilder().setLight(ColorRGBA.newBuilder()
                .setRed(red)
                .setGreen(green)
                .setBlue(blue)
                .setAlpha(DoubleValue.newBuilder().setValue(alpha).build())).build()).build();
            gradientBuilder.addColors(color);
        }
        backgroundBuilder.setGradient(gradientBuilder.build());
    }
}

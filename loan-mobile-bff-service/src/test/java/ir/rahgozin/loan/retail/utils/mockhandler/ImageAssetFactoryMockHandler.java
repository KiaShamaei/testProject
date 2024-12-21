package ir.rahgozin.loan.retail.utils.mockhandler;

import com.blubank.commons.types.types.BImageAsset;
import com.blubank.commons.types.types.BImageAssetRasterRelativePath;
import org.springframework.context.annotation.Profile;
import solutions.saman.presentation.ImageAsset;

@Profile("test")
public class ImageAssetFactoryMockHandler {
    public static ImageAsset mockImageAsset() {
        return BImageAsset.builder("light.com")
                .svgRelativePath("svg.com")
                .pdfRelativePath("pdf.com")
                .rasterRelativePath(BImageAssetRasterRelativePath.builder()
                        .hdpi("hdpi.com")
                        .mdpi("mdpi.com")
                        .xhdpi("xhdpi.com")
                        .xxhdpi("xxhdpi.com")
                        .xxxhdpi("xxxhdpi.com")
                        .build()
                )

                .darkStyle(BImageAsset.builder("dark.com")
                        .svgRelativePath("svg.com")
                        .pdfRelativePath("pdf.com")
                        .rasterRelativePath(BImageAssetRasterRelativePath.builder()
                                .hdpi("hdpi.com")
                                .mdpi("mdpi.com")
                                .xhdpi("xhdpi.com")
                                .xxhdpi("xxhdpi.com")
                                .xxxhdpi("xxxhdpi.com")
                                .build()
                        )
                        .build().toProto())
                .build().toProto();
    }
}

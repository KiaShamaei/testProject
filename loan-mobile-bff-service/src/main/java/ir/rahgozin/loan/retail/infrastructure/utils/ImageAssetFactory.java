package ir.rahgozin.loan.retail.infrastructure.utils;

import com.blubank.commons.types.types.BImageAsset;

import com.blubank.commons.types.types.BImageAssetAnimation;
import com.blubank.commons.types.types.BImageAssetRasterRelativePath;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import solutions.saman.base.URI;
import solutions.saman.presentation.ImageAsset;

import java.util.Optional;


@Setter
@Getter
@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ImageAssetFactory {

    private static final String IMAGES_BUCKET_NAME = "images";
    private static final String ICON_PATH = "loan/icon";
    private static final String PICTURE_LIGHT_PATH = "loan/picture/light";
    private static final String PICTURE_DARK_PATH = "loan/picture/dark";
    private static final String svgFileType = "svg";
    private static final String pdfFileType = "pdf";
    private static final String pngFileType = "png";
    private static final String lottieFileType = "lottie";
    private static final String lottieJsonFileType = "json";


    RequestUtil requestUtil;

    /***
     * Icons don't need darkStyle object, clients will handle darkStyle
     * @param relativePath relative icon path inside ICON_PATH
     * @return minio iconPath for pdf, svg, png including just lightStyle
     */
    public ImageAsset createIconPath(String relativePath) {
        try {
            return ImageAsset.newBuilder()
                    .setBaseUri(
                            URI.newBuilder().setAbsoluteString(requestUtil.getAbsoluteDownloadURI().toString()).build())
                    .setSvgRelativePath(
                            getNativeUrl(IMAGES_BUCKET_NAME, ICON_PATH, relativePath, relativePath, svgFileType))
                    .setPdfRelativePath(
                            getNativeUrl(IMAGES_BUCKET_NAME, ICON_PATH, relativePath, relativePath, pdfFileType))
                    .build();
        } catch (Exception e) {
            return ImageAsset.getDefaultInstance();
        }
    }

    /***
     * Images do need darkStyle object
     * @param relativePath relative image path inside PICTURE_LIGHT_PATH and PICTURE_DARK_PATH
     * @param fileName file name sometimes can be same as relativePath
     * @return minio imagePath for pdf, svg, png including both lightStyle and darkStyle
     */
    public ImageAsset createImagePath(String relativePath, String fileName) {
        try {
            return BImageAsset.builder(requestUtil.getAbsoluteDownloadURI().toString())
                    .svgRelativePath(
                            getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_LIGHT_PATH, relativePath, fileName, svgFileType))
                    .pdfRelativePath(
                            getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_LIGHT_PATH, relativePath, fileName, pdfFileType))
                    .rasterRelativePath(BImageAssetRasterRelativePath.builder()
                            .hdpi(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_LIGHT_PATH, relativePath, fileName, pngFileType))
                            .mdpi(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_LIGHT_PATH, relativePath, fileName, pngFileType))
                            .xhdpi(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_LIGHT_PATH, relativePath, fileName, pngFileType))
                            .xxhdpi(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_LIGHT_PATH, relativePath, fileName, pngFileType))
                            .xxxhdpi(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_LIGHT_PATH, relativePath, fileName, pngFileType))
                            .build()
                    )
                    .darkStyle(BImageAsset.builder(requestUtil.getAbsoluteDownloadURI().toString())
                            .svgRelativePath(
                                    getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_DARK_PATH, relativePath, fileName, svgFileType))
                            .pdfRelativePath(
                                    getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_DARK_PATH, relativePath, fileName, pdfFileType))
                            .rasterRelativePath(BImageAssetRasterRelativePath.builder()
                                    .hdpi(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_DARK_PATH, relativePath, fileName, pngFileType))
                                    .mdpi(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_DARK_PATH, relativePath, fileName, pngFileType))
                                    .xhdpi(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_DARK_PATH, relativePath, fileName, pngFileType))
                                    .xxhdpi(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_DARK_PATH, relativePath, fileName, pngFileType))
                                    .xxxhdpi(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_DARK_PATH, relativePath, fileName, pngFileType))
                                    .build()
                            )
                            .build().toProto())
                    .build().toProto();
        } catch (Exception e) {
            return ImageAsset.getDefaultInstance();
        }
    }

    /***
     * Images do need darkStyle object
     * @param relativePath relative image path inside PICTURE_LIGHT_PATH and PICTURE_DARK_PATH
     * @param fileName file name sometimes can be same as relativePath
     * @return minio imagePath for pdf, svg, png including both lightStyle and darkStyle
     */
    public ImageAsset createAnimatedImagePath(String relativePath, String fileName) {
        try {
            return BImageAsset.builder(requestUtil.getAbsoluteDownloadURI().toString())
                    .svgRelativePath(
                            getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_LIGHT_PATH, relativePath, fileName, svgFileType))
                    .pdfRelativePath(
                            getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_LIGHT_PATH, relativePath, fileName, pdfFileType))
                    .rasterRelativePath(BImageAssetRasterRelativePath.builder()
                            .hdpi(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_LIGHT_PATH, relativePath, fileName, pngFileType))
                            .mdpi(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_LIGHT_PATH, relativePath, fileName, pngFileType))
                            .xhdpi(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_LIGHT_PATH, relativePath, fileName, pngFileType))
                            .xxhdpi(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_LIGHT_PATH, relativePath, fileName, pngFileType))
                            .xxxhdpi(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_LIGHT_PATH, relativePath, fileName, pngFileType))
                            .build()
                    )
                    .imageAssetAnimation(BImageAssetAnimation.builder()
                            .lottieJson(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_LIGHT_PATH, relativePath, fileName, lottieJsonFileType))
                            .lottie(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_LIGHT_PATH, relativePath, fileName, lottieFileType))
                            .build())
                    .darkStyle(BImageAsset.builder(requestUtil.getAbsoluteDownloadURI().toString())
                            .svgRelativePath(
                                    getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_DARK_PATH, relativePath, fileName, svgFileType))
                            .pdfRelativePath(
                                    getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_DARK_PATH, relativePath, fileName, pdfFileType))
                            .rasterRelativePath(BImageAssetRasterRelativePath.builder()
                                    .hdpi(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_DARK_PATH, relativePath, fileName, pngFileType))
                                    .mdpi(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_DARK_PATH, relativePath, fileName, pngFileType))
                                    .xhdpi(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_DARK_PATH, relativePath, fileName, pngFileType))
                                    .xxhdpi(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_DARK_PATH, relativePath, fileName, pngFileType))
                                    .xxxhdpi(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_DARK_PATH, relativePath, fileName, pngFileType))
                                    .build()
                            )
                            .imageAssetAnimation(BImageAssetAnimation.builder()
                                    .lottieJson(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_DARK_PATH, relativePath, fileName, lottieJsonFileType))
                                    .lottie(getNativeUrl(IMAGES_BUCKET_NAME, PICTURE_DARK_PATH, relativePath, fileName, lottieFileType))
                                    .build())
                            .build().toProto())
                    .build().toProto();
        } catch (Exception e) {
            return ImageAsset.getDefaultInstance();
        }
    }

    public String getNativeUrl(String parentBucket, String bucketName, String subBucketName, String fileName, String fileType) {
        StringBuilder url = new StringBuilder();
        url.append("/").append(parentBucket);
        Optional.ofNullable(bucketName).ifPresent(bn -> url.append("/").append(bn));
        Optional.ofNullable(subBucketName).ifPresent(sbn -> url.append("/").append(sbn));
        url.append("/").append(fileName).append(".").append(fileType);
        return url.toString();
    }

}

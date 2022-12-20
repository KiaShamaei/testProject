package ir.rahgozin.loan.mobilebff.utils;

import com.blubank.commons.types.types.BImageAsset;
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

    RequestUtil requestUtil;

    public ImageAsset loanIcon(String title) {
        try {
            return BImageAsset.builder(requestUtil.getAbsoluteDownloadDirectoryURI())
                    .svgRelativePath(
                            getNativeUrl(IMAGES_BUCKET_NAME,"loan", title,
                                    "svg")
                    )
                    .pdfRelativePath(
                            getNativeUrl(IMAGES_BUCKET_NAME,"loan", title,
                                    "pdf")
                    )
                    .build()
                    .toProto();
        } catch (Exception e) {
            return ImageAsset.getDefaultInstance();
        }

    }

    public ImageAsset loanReceiptBluIcon() {
        try {
            return ImageAsset.newBuilder()
                    .setBaseUri(URI.newBuilder().setAbsoluteString(requestUtil.getAbsoluteDownloadURI().toString()).build())
                    .setSvgRelativePath(
                            getNativeUrl(IMAGES_BUCKET_NAME,"loan", "blu-logo" ,
                                    "svg"))
                    .setPdfRelativePath(
                            getNativeUrl(IMAGES_BUCKET_NAME,"loan", "blu-logo" ,
                                    "pdf"))
                    .build();
        } catch (Exception e) {
            return ImageAsset.getDefaultInstance();
        }
    }

    //TODO hanieh: set product1 & product2 paths after the whitlistId's are finalized.
    public ImageAsset loanProductBanner(String whitelistId, String color) {
        try {
            return ImageAsset.newBuilder()

                    .setBaseUri(URI.newBuilder().setAbsoluteString(requestUtil.getAbsoluteDownloadURI().toString()).build())

                    .setSvgRelativePath(
                            getNativeUrl(IMAGES_BUCKET_NAME,"loan/product-card", color ,
                                    "svg"))
                    .setPdfRelativePath(
                            getNativeUrl(IMAGES_BUCKET_NAME,"loan/product-card", color ,
                                    "pdf"))
                    .build();
        } catch (Exception e) {
            return ImageAsset.getDefaultInstance();
        }
    }

    public String getNativeUrl(String parentBucket, String bucketName, String subBucketName, String fileType){
        StringBuilder url = new StringBuilder();
        url.append("/").append(parentBucket);
        Optional.ofNullable(bucketName).ifPresent( bn-> url.append("/").append(bn));
        Optional.ofNullable(subBucketName).ifPresent( sbn-> url.append("/").append(sbn));
        url.append("/").append(fileType).append("/").append(subBucketName).append(
                ".").append(fileType);
        return url.toString();
    }

}

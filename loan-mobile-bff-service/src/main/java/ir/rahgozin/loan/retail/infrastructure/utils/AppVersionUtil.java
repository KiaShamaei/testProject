package ir.rahgozin.loan.retail.infrastructure.utils;

import lombok.extern.log4j.Log4j2;

import java.util.*;

@Log4j2
public class AppVersionUtil {

    public static boolean isVersionGreaterThanOrEqual(String appVersion, String minRequiredVersion) {

        if (Objects.isNull(minRequiredVersion)) {
            return false;
        }
        List<String> appVersionParts = List.of(appVersion.split("\\."));
        List<String> minRequiredVersionParts = List.of(minRequiredVersion.split("\\."));

        // Ensure both lists have the same number of parts to avoid potential index out-of-bounds exceptions
        if (appVersionParts.size() != minRequiredVersionParts.size()) {
            throw new IllegalArgumentException("App version and min required version lists must have the same length");
        }
        log.info("app version : {} and  minRequiredVersion : {}", appVersion, minRequiredVersion);

        // Iterate through each version part, comparing them in order
        for (int i = 0; i < appVersionParts.size(); i++) {
            int appVersionPart = Integer.parseInt(appVersionParts.get(i));
            int minConfPart = Integer.parseInt(minRequiredVersionParts.get(i));

            // App version part is greater than the minimum required part: it's supported
            if (appVersionPart > minConfPart) {
                log.info("app version higher than min required version");
                return true;
            } else if (appVersionPart < minConfPart) {
                // App version part is less than the minimum required part: it's not supported
                log.info("app version lower than min required version");
                return false;
            }
            // If parts are equal, continue comparing next parts
        }
        // All parts compared equally: app version is exactly the minimum required version
        log.info("app version equal to min required version");
        return true;
    }

}

package com.sportsclub.model.interfaces;

import java.time.LocalDate;

/**
 * Capability interface implemented by staff and activities that require safety certification.
 */
public interface Certifiable {

    String getCertificationId();

    LocalDate getCertificationExpiry();

    String getSafetyRequirements();

    default boolean isCertificationValid() {
        LocalDate expiry = getCertificationExpiry();
        return expiry != null && !expiry.isBefore(LocalDate.now());
    }
}

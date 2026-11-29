package net.softm.care.homecare;

import com.google.android.ump.ConsentInformation.ConsentStatus;
import com.google.android.ump.ConsentInformation.PrivacyOptionsRequirementStatus;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class WelcomeAdPermissionTest {
    @Test public void waitsForUmpToDetermineTheRegion() {
        assertEquals("pending", MainActivity.welcomeAdPermission(ConsentStatus.UNKNOWN, PrivacyOptionsRequirementStatus.NOT_REQUIRED, true));
        assertEquals("pending", MainActivity.welcomeAdPermission(ConsentStatus.NOT_REQUIRED, PrivacyOptionsRequirementStatus.UNKNOWN, true));
    }

    @Test public void googleConsentAloneDoesNotEnableKakao() {
        assertEquals("off", MainActivity.welcomeAdPermission(ConsentStatus.OBTAINED, PrivacyOptionsRequirementStatus.NOT_REQUIRED, true));
        assertEquals("off", MainActivity.welcomeAdPermission(ConsentStatus.REQUIRED, PrivacyOptionsRequirementStatus.NOT_REQUIRED, false));
        assertEquals("off", MainActivity.welcomeAdPermission(ConsentStatus.NOT_REQUIRED, PrivacyOptionsRequirementStatus.REQUIRED, true));
    }

    @Test public void permitsOnlyAnEligibleSessionWithNoConsentRequirement() {
        assertEquals("ready", MainActivity.welcomeAdPermission(ConsentStatus.NOT_REQUIRED, PrivacyOptionsRequirementStatus.NOT_REQUIRED, true));
        assertEquals("off", MainActivity.welcomeAdPermission(ConsentStatus.NOT_REQUIRED, PrivacyOptionsRequirementStatus.NOT_REQUIRED, false));
    }
}

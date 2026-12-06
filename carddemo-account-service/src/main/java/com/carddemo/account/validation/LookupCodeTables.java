package com.carddemo.account.validation;

import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * In-memory lookup tables loaded from resources extracted directly from app/cpy/CSLKPCDY.cpy:
 * - VALID-GENERAL-PURP-CODE (North America phone area codes)
 * - VALID-US-STATE-CODE (US state & territory codes)
 * - VALID-US-STATE-ZIP-CD2-COMBO (State + first 2 digits of ZIP)
 */
@Component
public class LookupCodeTables {

    private final Set<String> validGeneralPurposeAreaCodes;
    private final Set<String> validUsStateCodes;
    private final Set<String> validUsStateZip2Combos;

    public LookupCodeTables() {
        this.validGeneralPurposeAreaCodes = loadSet("lookups/area-codes.txt");
        this.validUsStateCodes = loadSet("lookups/state-codes.txt");
        this.validUsStateZip2Combos = loadSet("lookups/state-zip-codes.txt");
    }

    private Set<String> loadSet(String resourcePath) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IllegalStateException("Missing lookup resource: " + resourcePath);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                return Collections.unmodifiableSet(
                        reader.lines()
                                .map(String::trim)
                                .filter(line -> !line.isEmpty())
                                .collect(Collectors.toSet())
                );
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load lookup resource: " + resourcePath, e);
        }
    }

    public boolean isValidGeneralPurposeAreaCode(String areaCode) {
        return areaCode != null && validGeneralPurposeAreaCodes.contains(areaCode.trim());
    }

    public boolean isValidUsStateCode(String stateCode) {
        return stateCode != null && validUsStateCodes.contains(stateCode.trim().toUpperCase());
    }

    public boolean isValidUsStateZipCombo(String stateCode, String zipCode) {
        if (stateCode == null || zipCode == null || zipCode.trim().length() < 2) {
            return false;
        }
        String combo = stateCode.trim().toUpperCase() + zipCode.trim().substring(0, 2);
        return validUsStateZip2Combos.contains(combo);
    }

    public Set<String> getValidGeneralPurposeAreaCodes() {
        return validGeneralPurposeAreaCodes;
    }

    public Set<String> getValidUsStateCodes() {
        return validUsStateCodes;
    }

    public Set<String> getValidUsStateZip2Combos() {
        return validUsStateZip2Combos;
    }
}

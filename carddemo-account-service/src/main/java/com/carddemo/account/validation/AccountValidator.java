package com.carddemo.account.validation;

import com.carddemo.account.dto.AccountUpdateRequest;
import com.carddemo.account.exception.AccountValidationException;
import com.carddemo.account.exception.CobolMessages;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Ports COBOL field validation routines from:
 * - COACTVWC.cbl (2210-EDIT-ACCOUNT)
 * - COACTUPC.cbl (1200-EDIT-MAP-INPUTS through 1280-EDIT-US-STATE-ZIP-CD)
 * - CSUTLDPY.cpy (EDIT-DATE-CCYYMMDD, EDIT-DATE-OF-BIRTH)
 */
@Component
public class AccountValidator {

    private static final BigDecimal MAX_SIGNED_9V2 = new BigDecimal("9999999999.99");
    private static final BigDecimal MIN_SIGNED_9V2 = new BigDecimal("-9999999999.99");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\(?(\\d{0,3}|[^)-]*)\\)?[- ]?(\\d{0,3}|[^-]*)[- ]?(\\d{0,4}|.*)$");
    private static final Pattern STRICT_PHONE_FORMAT = Pattern.compile("^\\(([^)]*)\\)([^-]*)-(.*)$");

    private final LookupCodeTables lookupCodeTables;
    private final Clock clock;

    @Autowired
    public AccountValidator(LookupCodeTables lookupCodeTables) {
        this(lookupCodeTables, Clock.systemDefaultZone());
    }

    public AccountValidator(LookupCodeTables lookupCodeTables, Clock clock) {
        this.lookupCodeTables = lookupCodeTables;
        this.clock = clock;
    }

    /**
     * Ports COACTVWC 2210-EDIT-ACCOUNT / COACTUPC 1210-EDIT-ACCOUNT.
     * Validates that the account ID is a non-zero 11-digit numeric value.
     */
    public Long validateAndParseAccountId(String rawAcctId) {
        if (rawAcctId == null || rawAcctId.trim().isEmpty()) {
            throw new AccountValidationException(CobolMessages.ACCT_NOT_PROVIDED);
        }
        String trimmed = rawAcctId.trim();
        if (trimmed.length() != 11 || !isAllDigits(trimmed)) {
            throw new AccountValidationException(CobolMessages.ACCT_NOT_VALID_11_DIGITS);
        }
        long id = Long.parseLong(trimmed);
        if (id == 0L) {
            throw new AccountValidationException(CobolMessages.ACCT_NOT_VALID_11_DIGITS);
        }
        return id;
    }

    /**
     * Ports COACTUPC 1200-EDIT-MAP-INPUTS in exact field order.
     */
    public void validateUpdateRequest(AccountUpdateRequest req) {
        if (req == null) {
            throw new AccountValidationException("No input received");
        }
        List<String> errors = new ArrayList<>();

        editYesNo("Account Status", req.getActiveStatus(), errors);
        editDateCcyymmdd("Open Date", req.getOpenDate(), errors);
        editSigned9v2("Credit Limit", req.getCreditLimit(), errors);
        editDateCcyymmdd("Expiry Date", req.getExpirationDate(), errors);
        editSigned9v2("Cash Credit Limit", req.getCashCreditLimit(), errors);
        editDateCcyymmdd("Reissue Date", req.getReissueDate(), errors);
        editSigned9v2("Current Balance", req.getCurrBal(), errors);
        editSigned9v2("Current Cycle Credit Limit", req.getCurrCycCredit(), errors);
        editSigned9v2("Current Cycle Debit Limit", req.getCurrCycDebit(), errors);

        editUsSsn(req.getSsn(), errors);

        LocalDate dob = editDateCcyymmdd("Date of Birth", req.getDob(), errors);
        if (dob != null) {
            editDateOfBirth("Date of Birth", dob, errors);
        }

        if (editNumReqd("FICO Score", req.getFicoCreditScore(), 3, errors)) {
            editFicoScore("FICO Score", Integer.parseInt(req.getFicoCreditScore().trim()), errors);
        }

        editAlphaReqd("First Name", req.getFirstName(), 25, errors);
        editAlphaOpt("Middle Name", req.getMiddleName(), 25, errors);
        editAlphaReqd("Last Name", req.getLastName(), 25, errors);

        editMandatory("Address Line 1", req.getAddrLine1(), 50, errors);

        boolean stateValid = editAlphaReqd("State", req.getStateCode(), 2, errors);
        if (stateValid) {
            stateValid = editUsStateCode("State", req.getStateCode(), errors);
        }

        boolean zipValid = editNumReqd("Zip", req.getZipCode(), 5, errors);

        editAlphaReqd("City", req.getCity(), 50, errors);
        editAlphaReqd("Country", req.getCountryCode(), 3, errors);

        editUsPhoneNum("Phone Number 1", req.getPhoneNum1(), errors);
        editUsPhoneNum("Phone Number 2", req.getPhoneNum2(), errors);

        editNumReqd("EFT Account Id", req.getEftAccountId(), 10, errors);
        editYesNo("Primary Card Holder", req.getPrimaryCardHolderInd(), errors);

        if (stateValid && zipValid) {
            if (!lookupCodeTables.isValidUsStateZipCombo(req.getStateCode(), req.getZipCode())) {
                errors.add(CobolMessages.INVALID_ZIP_FOR_STATE);
            }
        }

        if (!errors.isEmpty()) {
            throw new AccountValidationException(errors);
        }
    }

    // 1215-EDIT-MANDATORY
    public boolean editMandatory(String fieldName, String value, int maxLen, List<String> errors) {
        if (isBlank(value)) {
            errors.add(fieldName + " must be supplied.");
            return false;
        }
        if (value.trim().length() > maxLen) {
            errors.add(fieldName + " exceeds maximum length of " + maxLen + ".");
            return false;
        }
        return true;
    }

    // 1220-EDIT-YESNO
    public boolean editYesNo(String fieldName, String value, List<String> errors) {
        if (isBlank(value) || "0".equals(value.trim())) {
            errors.add(fieldName + " must be supplied.");
            return false;
        }
        String upper = value.trim().toUpperCase();
        if (!"Y".equals(upper) && !"N".equals(upper)) {
            errors.add(fieldName + " must be Y or N.");
            return false;
        }
        return true;
    }

    // 1225-EDIT-ALPHA-REQD (INSPECT CONVERTING LIT-ALL-ALPHA-FROM TO SPACES)
    public boolean editAlphaReqd(String fieldName, String value, int maxLen, List<String> errors) {
        if (isBlank(value)) {
            errors.add(fieldName + " must be supplied.");
            return false;
        }
        return checkAlphaOnly(fieldName, value, maxLen, errors);
    }

    // 1235-EDIT-ALPHA-OPT
    public boolean editAlphaOpt(String fieldName, String value, int maxLen, List<String> errors) {
        if (isBlank(value)) {
            return true;
        }
        return checkAlphaOnly(fieldName, value, maxLen, errors);
    }

    private boolean checkAlphaOnly(String fieldName, String value, int maxLen, List<String> errors) {
        String trimmed = value.trim();
        if (trimmed.length() > maxLen) {
            errors.add(fieldName + " exceeds maximum length of " + maxLen + ".");
            return false;
        }
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            boolean isAsciiLetter = (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z');
            if (!isAsciiLetter && c != ' ') {
                errors.add(fieldName + " can have alphabets only.");
                return false;
            }
        }
        return true;
    }

    // 1245-EDIT-NUM-REQD
    public boolean editNumReqd(String fieldName, String value, int exactLen, List<String> errors) {
        if (isBlank(value)) {
            errors.add(fieldName + " must be supplied.");
            return false;
        }
        String trimmed = value.trim();
        if (trimmed.length() > exactLen || !isAllDigits(trimmed)) {
            errors.add(fieldName + " must be all numeric.");
            return false;
        }
        if (Long.parseLong(trimmed) == 0L) {
            errors.add(fieldName + " must not be zero.");
            return false;
        }
        return true;
    }

    // 1250-EDIT-SIGNED-9V2
    public boolean editSigned9v2(String fieldName, BigDecimal value, List<String> errors) {
        if (value == null) {
            errors.add(fieldName + " must be supplied.");
            return false;
        }
        if (value.scale() > 2 || value.compareTo(MAX_SIGNED_9V2) > 0 || value.compareTo(MIN_SIGNED_9V2) < 0) {
            errors.add(fieldName + " is not valid");
            return false;
        }
        return true;
    }

    // CSUTLDPY EDIT-DATE-CCYYMMDD (accepts YYYY-MM-DD or YYYYMMDD)
    public LocalDate editDateCcyymmdd(String fieldName, String rawDate, List<String> errors) {
        if (isBlank(rawDate)) {
            errors.add(fieldName + " : Year must be supplied.");
            return null;
        }
        String trimmed = rawDate.trim();
        String yearStr;
        String monthStr;
        String dayStr;

        if (trimmed.contains("-")) {
            String[] parts = trimmed.split("-", -1);
            yearStr = parts.length > 0 ? parts[0].trim() : "";
            monthStr = parts.length > 1 ? parts[1].trim() : "";
            dayStr = parts.length > 2 ? parts[2].trim() : "";
        } else if (trimmed.length() == 8) {
            yearStr = trimmed.substring(0, 4);
            monthStr = trimmed.substring(4, 6);
            dayStr = trimmed.substring(6, 8);
        } else {
            errors.add(fieldName + " must be 4 digit number.");
            return null;
        }

        // EDIT-YEAR-CCYY
        if (yearStr.isEmpty()) {
            errors.add(fieldName + " : Year must be supplied.");
            return null;
        }
        if (yearStr.length() != 4 || !isAllDigits(yearStr)) {
            errors.add(fieldName + " must be 4 digit number.");
            return null;
        }
        int century = Integer.parseInt(yearStr.substring(0, 2));
        if (century != 19 && century != 20) {
            errors.add(fieldName + " : Century is not valid.");
            return null;
        }
        int year = Integer.parseInt(yearStr);

        // EDIT-MONTH
        if (monthStr.isEmpty()) {
            errors.add(fieldName + " : Month must be supplied.");
            return null;
        }
        if (!isAllDigits(monthStr)) {
            errors.add(fieldName + ": Month must be a number between 1 and 12.");
            return null;
        }
        int month = Integer.parseInt(monthStr);
        if (month < 1 || month > 12) {
            errors.add(fieldName + ": Month must be a number between 1 and 12.");
            return null;
        }

        // EDIT-DAY
        if (dayStr.isEmpty()) {
            errors.add(fieldName + " : Day must be supplied.");
            return null;
        }
        if (!isAllDigits(dayStr)) {
            errors.add(fieldName + ":day must be a number between 1 and 31.");
            return null;
        }
        int day = Integer.parseInt(dayStr);
        if (day < 1 || day > 31) {
            errors.add(fieldName + ":day must be a number between 1 and 31.");
            return null;
        }

        // EDIT-DAY-MONTH-YEAR
        boolean is31DayMonth = (month == 1 || month == 3 || month == 5 || month == 7
                || month == 8 || month == 10 || month == 12);
        if (!is31DayMonth && day == 31) {
            errors.add(fieldName + ":Cannot have 31 days in this month.");
            return null;
        }
        if (month == 2 && day == 30) {
            errors.add(fieldName + ":Cannot have 30 days in this month.");
            return null;
        }
        if (month == 2 && day == 29) {
            boolean isLeap = (year % 100 == 0) ? (year % 400 == 0) : (year % 4 == 0);
            if (!isLeap) {
                errors.add(fieldName + ":Not a leap year.Cannot have 29 days in this month.");
                return null;
            }
        }

        return LocalDate.of(year, month, day);
    }

    // CSUTLDPY EDIT-DATE-OF-BIRTH
    public boolean editDateOfBirth(String fieldName, LocalDate dob, List<String> errors) {
        LocalDate today = LocalDate.now(clock);
        if (!today.isAfter(dob)) {
            errors.add(fieldName + ":cannot be in the future");
            return false;
        }
        return true;
    }

    // 1265-EDIT-US-SSN (accepts xxx-xx-xxxx or xxxxxxxxx)
    public boolean editUsSsn(String rawSsn, List<String> errors) {
        String part1;
        String part2;
        String part3;
        if (isBlank(rawSsn)) {
            part1 = "";
            part2 = "";
            part3 = "";
        } else {
            String trimmed = rawSsn.trim();
            if (trimmed.contains("-")) {
                String[] parts = trimmed.split("-", -1);
                part1 = parts.length > 0 ? parts[0] : "";
                part2 = parts.length > 1 ? parts[1] : "";
                part3 = parts.length > 2 ? parts[2] : "";
            } else if (trimmed.length() == 9) {
                part1 = trimmed.substring(0, 3);
                part2 = trimmed.substring(3, 5);
                part3 = trimmed.substring(5, 9);
            } else {
                part1 = trimmed;
                part2 = "";
                part3 = "";
            }
        }

        boolean p1Valid = editNumReqd("SSN: First 3 chars", part1, 3, errors);
        if (p1Valid) {
            if (part1.length() != 3) {
                errors.add("SSN: First 3 chars must be all numeric.");
                p1Valid = false;
            } else {
                int p1 = Integer.parseInt(part1);
                if (p1 == 0 || p1 == 666 || (p1 >= 900 && p1 <= 999)) {
                    errors.add("SSN: First 3 chars: should not be 000, 666, or between 900 and 999");
                    p1Valid = false;
                }
            }
        }

        boolean p2Valid = editNumReqd("SSN 4th & 5th chars", part2, 2, errors);
        if (p2Valid && part2.length() != 2) {
            errors.add("SSN 4th & 5th chars must be all numeric.");
            p2Valid = false;
        }

        boolean p3Valid = editNumReqd("SSN Last 4 chars", part3, 4, errors);
        if (p3Valid && part3.length() != 4) {
            errors.add("SSN Last 4 chars must be all numeric.");
            p3Valid = false;
        }

        return p1Valid && p2Valid && p3Valid;
    }

    // 1270-EDIT-US-STATE-CD
    public boolean editUsStateCode(String fieldName, String stateCode, List<String> errors) {
        if (!lookupCodeTables.isValidUsStateCode(stateCode)) {
            errors.add(fieldName + ": is not a valid state code");
            return false;
        }
        return true;
    }

    // 1275-EDIT-FICO-SCORE
    public boolean editFicoScore(String fieldName, int ficoScore, List<String> errors) {
        if (ficoScore < 300 || ficoScore > 850) {
            errors.add(fieldName + ": should be between 300 and 850");
            return false;
        }
        return true;
    }

    // 1260-EDIT-US-PHONE-NUM
    public boolean editUsPhoneNum(String fieldName, String rawPhone, List<String> errors) {
        if (isBlank(rawPhone)) {
            return true;
        }
        String trimmed = rawPhone.trim();
        String partA;
        String partB;
        String partC;

        Matcher strict = STRICT_PHONE_FORMAT.matcher(trimmed);
        if (strict.matches()) {
            partA = strict.group(1).trim();
            partB = strict.group(2).trim();
            partC = strict.group(3).trim();
        } else {
            Matcher relaxed = PHONE_PATTERN.matcher(trimmed);
            if (relaxed.matches()) {
                partA = relaxed.group(1).trim();
                partB = relaxed.group(2).trim();
                partC = relaxed.group(3).trim();
            } else {
                errors.add(fieldName + ": Area code must be A 3 digit number.");
                return false;
            }
        }

        if (partA.isEmpty() && partB.isEmpty() && partC.isEmpty()) {
            return true;
        }

        boolean valid = true;

        // EDIT-AREA-CODE
        if (partA.isEmpty()) {
            errors.add(fieldName + ": Area code must be supplied.");
            valid = false;
        } else if (partA.length() != 3 || !isAllDigits(partA)) {
            errors.add(fieldName + ": Area code must be A 3 digit number.");
            valid = false;
        } else if (Integer.parseInt(partA) == 0) {
            errors.add(fieldName + ": Area code cannot be zero");
            valid = false;
        } else if (!lookupCodeTables.isValidGeneralPurposeAreaCode(partA)) {
            errors.add(fieldName + ": Not valid North America general purpose area code");
            valid = false;
        }

        // EDIT-US-PHONE-PREFIX
        if (partB.isEmpty()) {
            errors.add(fieldName + ": Prefix code must be supplied.");
            valid = false;
        } else if (partB.length() != 3 || !isAllDigits(partB)) {
            errors.add(fieldName + ": Prefix code must be A 3 digit number.");
            valid = false;
        } else if (Integer.parseInt(partB) == 0) {
            errors.add(fieldName + ": Prefix code cannot be zero");
            valid = false;
        }

        // EDIT-US-PHONE-LINENUM
        if (partC.isEmpty()) {
            errors.add(fieldName + ": Line number code must be supplied.");
            valid = false;
        } else if (partC.length() != 4 || !isAllDigits(partC)) {
            errors.add(fieldName + ": Line number code must be A 4 digit number.");
            valid = false;
        } else if (Integer.parseInt(partC) == 0) {
            errors.add(fieldName + ": Line number code cannot be zero");
            valid = false;
        }

        return valid;
    }

    public static String normalizeSsnDigits(String rawSsn) {
        if (rawSsn == null) {
            return null;
        }
        return rawSsn.replace("-", "").trim();
    }

    public static String formatSsnForDisplay(String ssnDigits) {
        if (ssnDigits == null) {
            return null;
        }
        String digits = ssnDigits.replace("-", "").trim();
        if (digits.length() == 9) {
            return digits.substring(0, 3) + "-" + digits.substring(3, 5) + "-" + digits.substring(5, 9);
        }
        return digits;
    }

    public static String normalizePhoneForStorage(String rawPhone) {
        if (rawPhone == null || rawPhone.trim().isEmpty()) {
            return "";
        }
        String digits = rawPhone.replaceAll("\\D", "");
        if (digits.length() == 10) {
            return "(" + digits.substring(0, 3) + ")" + digits.substring(3, 6) + "-" + digits.substring(6, 10);
        }
        return rawPhone.trim();
    }

    public static String formatAccountId(Long acctId) {
        return acctId == null ? null : String.format("%011d", acctId);
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static boolean isAllDigits(String s) {
        if (s == null || s.isEmpty()) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }
}

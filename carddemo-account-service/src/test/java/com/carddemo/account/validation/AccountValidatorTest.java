package com.carddemo.account.validation;

import com.carddemo.account.dto.AccountUpdateRequest;
import com.carddemo.account.exception.AccountValidationException;
import com.carddemo.account.exception.CobolMessages;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountValidatorTest {

    private LookupCodeTables lookupCodeTables;
    private AccountValidator validator;

    @BeforeEach
    void setUp() {
        lookupCodeTables = new LookupCodeTables();
        Clock fixedClock = Clock.fixed(Instant.parse("2026-06-15T00:00:00Z"), ZoneOffset.UTC);
        validator = new AccountValidator(lookupCodeTables, fixedClock);
    }

    @Test
    void validateAccountId_acceptsValid11DigitIdWithLeadingZeros() {
        assertThat(validator.validateAndParseAccountId("00000000001")).isEqualTo(1L);
        assertThat(validator.validateAndParseAccountId("12345678901")).isEqualTo(12345678901L);
    }

    @Test
    void validateAccountId_rejectsBlankZeroNonNumericOrWrongLength() {
        assertThatThrownBy(() -> validator.validateAndParseAccountId(""))
                .isInstanceOf(AccountValidationException.class)
                .hasMessage(CobolMessages.ACCT_NOT_PROVIDED);

        assertThatThrownBy(() -> validator.validateAndParseAccountId("00000000000"))
                .isInstanceOf(AccountValidationException.class)
                .hasMessage(CobolMessages.ACCT_NOT_VALID_11_DIGITS);

        assertThatThrownBy(() -> validator.validateAndParseAccountId("0000000001A"))
                .isInstanceOf(AccountValidationException.class)
                .hasMessage(CobolMessages.ACCT_NOT_VALID_11_DIGITS);

        assertThatThrownBy(() -> validator.validateAndParseAccountId("12345"))
                .isInstanceOf(AccountValidationException.class)
                .hasMessage(CobolMessages.ACCT_NOT_VALID_11_DIGITS);
    }

    @Test
    void validateUpdateRequest_passesForValidPayload() {
        AccountUpdateRequest req = validRequest();
        validator.validateUpdateRequest(req);
    }

    @Test
    void validateUpdateRequest_rejectsInvalidYesNoStatus() {
        AccountUpdateRequest req = validRequest();
        req.setActiveStatus("X");

        assertThatThrownBy(() -> validator.validateUpdateRequest(req))
                .isInstanceOf(AccountValidationException.class)
                .hasMessage("Account Status must be Y or N.");
    }

    @Test
    void validateUpdateRequest_rejectsNonAlphaNames() {
        AccountUpdateRequest req = validRequest();
        req.setFirstName("John123");

        assertThatThrownBy(() -> validator.validateUpdateRequest(req))
                .isInstanceOf(AccountValidationException.class)
                .hasMessage("First Name can have alphabets only.");
    }

    @Test
    void validateUpdateRequest_allowsBlankOptionalMiddleName() {
        AccountUpdateRequest req = validRequest();
        req.setMiddleName("");
        validator.validateUpdateRequest(req);
    }

    @Test
    void validateUpdateRequest_rejectsInvalidLeapYearAndFutureDob() {
        AccountUpdateRequest nonLeap = validRequest();
        nonLeap.setOpenDate("2023-02-29");
        assertThatThrownBy(() -> validator.validateUpdateRequest(nonLeap))
                .isInstanceOf(AccountValidationException.class)
                .hasMessage("Open Date:Not a leap year.Cannot have 29 days in this month.");

        AccountUpdateRequest leapOk = validRequest();
        leapOk.setOpenDate("2024-02-29");
        validator.validateUpdateRequest(leapOk);

        AccountUpdateRequest futureDob = validRequest();
        futureDob.setDob("2026-06-16");
        assertThatThrownBy(() -> validator.validateUpdateRequest(futureDob))
                .isInstanceOf(AccountValidationException.class)
                .hasMessage("Date of Birth:cannot be in the future");
    }

    @Test
    void validateUpdateRequest_rejectsInvalidCenturyAndMonthAndDay() {
        AccountUpdateRequest badCentury = validRequest();
        badCentury.setOpenDate("1899-05-10");
        assertThatThrownBy(() -> validator.validateUpdateRequest(badCentury))
                .isInstanceOf(AccountValidationException.class)
                .hasMessage("Open Date : Century is not valid.");

        AccountUpdateRequest badMonth = validRequest();
        badMonth.setExpirationDate("2025-13-01");
        assertThatThrownBy(() -> validator.validateUpdateRequest(badMonth))
                .isInstanceOf(AccountValidationException.class)
                .hasMessage("Expiry Date: Month must be a number between 1 and 12.");

        AccountUpdateRequest badDay = validRequest();
        badDay.setReissueDate("2025-04-31");
        assertThatThrownBy(() -> validator.validateUpdateRequest(badDay))
                .isInstanceOf(AccountValidationException.class)
                .hasMessage("Reissue Date:Cannot have 31 days in this month.");
    }

    @Test
    void validateUpdateRequest_checksAreaCodeAgainstCslkpcdyTable() {
        assertThat(lookupCodeTables.isValidGeneralPurposeAreaCode("908")).isTrue();
        assertThat(lookupCodeTables.isValidGeneralPurposeAreaCode("999")).isFalse();

        AccountUpdateRequest req = validRequest();
        req.setPhoneNum1("(999)555-1234");
        assertThatThrownBy(() -> validator.validateUpdateRequest(req))
                .isInstanceOf(AccountValidationException.class)
                .hasMessage("Phone Number 1: Not valid North America general purpose area code");
    }

    @Test
    void validateUpdateRequest_allowsBlankOptionalPhoneNumbers() {
        AccountUpdateRequest req = validRequest();
        req.setPhoneNum1("");
        req.setPhoneNum2(null);
        validator.validateUpdateRequest(req);
    }

    @Test
    void validateUpdateRequest_rejectsInvalidSsnAndFicoRange() {
        AccountUpdateRequest badSsn = validRequest();
        badSsn.setSsn("666-12-3456");
        assertThatThrownBy(() -> validator.validateUpdateRequest(badSsn))
                .isInstanceOf(AccountValidationException.class)
                .hasMessage("SSN: First 3 chars: should not be 000, 666, or between 900 and 999");

        AccountUpdateRequest badFico = validRequest();
        badFico.setFicoCreditScore("299");
        assertThatThrownBy(() -> validator.validateUpdateRequest(badFico))
                .isInstanceOf(AccountValidationException.class)
                .hasMessage("FICO Score: should be between 300 and 850");
    }

    @Test
    void validateUpdateRequest_rejectsInvalidStateAndStateZipCombo() {
        AccountUpdateRequest badState = validRequest();
        badState.setStateCode("ZZ");
        assertThatThrownBy(() -> validator.validateUpdateRequest(badState))
                .isInstanceOf(AccountValidationException.class)
                .hasMessage("State: is not a valid state code");

        AccountUpdateRequest badZipCombo = validRequest();
        badZipCombo.setStateCode("CA");
        badZipCombo.setZipCode("10001"); // NY zip with CA state
        assertThatThrownBy(() -> validator.validateUpdateRequest(badZipCombo))
                .isInstanceOf(AccountValidationException.class)
                .hasMessage(CobolMessages.INVALID_ZIP_FOR_STATE);
    }

    private AccountUpdateRequest validRequest() {
        AccountUpdateRequest req = new AccountUpdateRequest();
        req.setActiveStatus("Y");
        req.setCurrBal(new BigDecimal("194.00"));
        req.setCreditLimit(new BigDecimal("2020.00"));
        req.setCashCreditLimit(new BigDecimal("1020.00"));
        req.setOpenDate("2014-11-20");
        req.setExpirationDate("2025-05-20");
        req.setReissueDate("2025-05-20");
        req.setCurrCycCredit(new BigDecimal("0.00"));
        req.setCurrCycDebit(new BigDecimal("0.00"));
        req.setGroupId("A000000000");

        req.setSsn("020-97-3888");
        req.setDob("1961-06-08");
        req.setFicoCreditScore("720");
        req.setFirstName("Immanuel");
        req.setMiddleName("Madeline");
        req.setLastName("Kessler");
        req.setAddrLine1("618 Deshaun Route");
        req.setAddrLine2("Apt 802");
        req.setCity("Charlotte");
        req.setStateCode("NC");
        req.setZipCode("28202");
        req.setCountryCode("USA");
        req.setPhoneNum1("(908)119-8310");
        req.setPhoneNum2("(212)555-0199");
        req.setGovtIssuedId("00000000000049368437");
        req.setEftAccountId("0053581756");
        req.setPrimaryCardHolderInd("Y");
        return req;
    }
}

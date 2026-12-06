package com.carddemo.account.loader;

import com.carddemo.account.entity.Account;
import com.carddemo.account.entity.Card;
import com.carddemo.account.entity.CardXref;
import com.carddemo.account.entity.Customer;
import com.carddemo.account.entity.DisclosureGroup;
import com.carddemo.account.entity.DisclosureGroupId;
import com.carddemo.account.entity.TransactionCategoryBalance;
import com.carddemo.account.entity.TransactionCategoryBalanceId;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Parses CardDemo ASCII fixed-width data files (app/data/ASCII/*.txt) according to COBOL copybooks:
 * - CVACT01Y.cpy (acctdata.txt)
 * - CVCUS01Y.cpy (custdata.txt)
 * - CVACT03Y.cpy (cardxref.txt)
 * - CVACT02Y.cpy (carddata.txt)
 * - CVTRA01Y.cpy (tcatbal.txt)
 * - CVTRA02Y.cpy (discgrp.txt)
 */
public final class CobolFixedWidthParser {

    private CobolFixedWidthParser() {
    }

    /**
     * Decodes COBOL signed zoned decimal (ASCII overpunch) with implied decimal places.
     * Trailing overpunch mapping:
     *   '{' -> +0, 'A'..'I' -> +1..+9
     *   '}' -> -0, 'J'..'R' -> -1..-9
     *   '0'..'9' -> unsigned/positive digit
     */
    public static BigDecimal parseZonedDecimal(String raw, int scale) {
        if (raw == null || raw.isBlank()) {
            return BigDecimal.ZERO.setScale(scale);
        }
        String s = raw.trim();
        char last = s.charAt(s.length() - 1);
        boolean negative = false;
        char lastDigit;

        if (last == '{') {
            lastDigit = '0';
        } else if (last >= 'A' && last <= 'I') {
            lastDigit = (char) ('1' + (last - 'A'));
        } else if (last == '}') {
            negative = true;
            lastDigit = '0';
        } else if (last >= 'J' && last <= 'R') {
            negative = true;
            lastDigit = (char) ('1' + (last - 'J'));
        } else if (last >= '0' && last <= '9') {
            lastDigit = last;
        } else {
            throw new IllegalArgumentException("Unsupported COBOL zoned decimal character '" + last + "' in: " + raw);
        }

        String digits = s.substring(0, s.length() - 1) + lastDigit;
        long unscaled = Long.parseLong(digits);
        if (negative) {
            unscaled = -unscaled;
        }
        return BigDecimal.valueOf(unscaled, scale);
    }

    public static Account parseAccount(String line) {
        Account a = new Account();
        a.setAcctId(Long.parseLong(slice(line, 0, 11).trim()));
        a.setActiveStatus(slice(line, 11, 12).trim());
        a.setCurrBal(parseZonedDecimal(slice(line, 12, 24), 2));
        a.setCreditLimit(parseZonedDecimal(slice(line, 24, 36), 2));
        a.setCashCreditLimit(parseZonedDecimal(slice(line, 36, 48), 2));
        a.setOpenDate(parseDate(slice(line, 48, 58)));
        a.setExpirationDate(parseDate(slice(line, 58, 68)));
        a.setReissueDate(parseDate(slice(line, 68, 78)));
        a.setCurrCycCredit(parseZonedDecimal(slice(line, 78, 90), 2));
        a.setCurrCycDebit(parseZonedDecimal(slice(line, 90, 102), 2));
        // Note: In app/data/ASCII/acctdata.txt and COACTUPC.cbl ACCT-UPDATE-RECORD,
        // ACCT-GROUP-ID occupies bytes 102..112 (10 chars) immediately after ACCT-CURR-CYC-DEBIT.
        a.setGroupId(slice(line, 102, 112).trim());
        return a;
    }

    public static Customer parseCustomer(String line) {
        Customer c = new Customer();
        c.setCustId(Long.parseLong(slice(line, 0, 9).trim()));
        c.setFirstName(slice(line, 9, 34).trim());
        c.setMiddleName(slice(line, 34, 59).trim());
        c.setLastName(slice(line, 59, 84).trim());
        c.setAddrLine1(slice(line, 84, 134).trim());
        c.setAddrLine2(slice(line, 134, 184).trim());
        c.setAddrLine3(slice(line, 184, 234).trim());
        c.setAddrStateCd(slice(line, 234, 236).trim());
        c.setAddrCountryCd(slice(line, 236, 239).trim());
        c.setAddrZip(slice(line, 239, 249).trim());
        c.setPhoneNum1(slice(line, 249, 264).trim());
        c.setPhoneNum2(slice(line, 264, 279).trim());
        c.setSsn(slice(line, 279, 288).trim());
        c.setGovtIssuedId(slice(line, 288, 308).trim());
        c.setDob(parseDate(slice(line, 308, 318)));
        c.setEftAccountId(slice(line, 318, 328).trim());
        c.setPriCardHolderInd(slice(line, 328, 329).trim());
        String ficoStr = slice(line, 329, 332).trim();
        c.setFicoCreditScore(ficoStr.isEmpty() ? null : Integer.parseInt(ficoStr));
        return c;
    }

    public static CardXref parseCardXref(String line) {
        String cardNum = slice(line, 0, 16).trim();
        Long custId = Long.parseLong(slice(line, 16, 25).trim());
        Long acctId = Long.parseLong(slice(line, 25, 36).trim());
        return new CardXref(cardNum, custId, acctId);
    }

    public static Card parseCard(String line) {
        Card c = new Card();
        c.setCardNum(slice(line, 0, 16).trim());
        c.setAcctId(Long.parseLong(slice(line, 16, 27).trim()));
        c.setCvvCd(Integer.parseInt(slice(line, 27, 30).trim()));
        c.setEmbossedName(slice(line, 30, 80).trim());
        c.setExpirationDate(parseDate(slice(line, 80, 90)));
        c.setActiveStatus(slice(line, 90, 91).trim());
        return c;
    }

    public static TransactionCategoryBalance parseTranCatBal(String line) {
        Long acctId = Long.parseLong(slice(line, 0, 11).trim());
        String tranTypeCd = slice(line, 11, 13).trim();
        Integer tranCatCd = Integer.parseInt(slice(line, 13, 17).trim());
        BigDecimal bal = parseZonedDecimal(slice(line, 17, 28), 2);
        return new TransactionCategoryBalance(new TransactionCategoryBalanceId(acctId, tranTypeCd, tranCatCd), bal);
    }

    public static DisclosureGroup parseDisclosureGroup(String line) {
        String groupId = slice(line, 0, 10).trim();
        String tranTypeCd = slice(line, 10, 12).trim();
        Integer tranCatCd = Integer.parseInt(slice(line, 12, 16).trim());
        BigDecimal intRate = parseZonedDecimal(slice(line, 16, 22), 2);
        return new DisclosureGroup(new DisclosureGroupId(groupId, tranTypeCd, tranCatCd), intRate);
    }

    private static LocalDate parseDate(String raw) {
        String s = raw == null ? "" : raw.trim();
        if (s.isEmpty() || "0000-00-00".equals(s)) {
            return null;
        }
        return LocalDate.parse(s);
    }

    private static String slice(String line, int start, int end) {
        if (line == null || start >= line.length()) {
            return "";
        }
        return line.substring(start, Math.min(end, line.length()));
    }
}

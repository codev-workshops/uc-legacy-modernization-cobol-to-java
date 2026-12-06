package com.carddemo.account.loader;

import com.carddemo.account.entity.Account;
import com.carddemo.account.entity.CardXref;
import com.carddemo.account.entity.Customer;
import com.carddemo.account.entity.DisclosureGroup;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class CobolFixedWidthParserTest {

    @Test
    void parseZonedDecimal_decodesPositiveAndNegativeOverpunch() {
        assertThat(CobolFixedWidthParser.parseZonedDecimal("00000001940{", 2))
                .isEqualByComparingTo(new BigDecimal("194.00"));
        assertThat(CobolFixedWidthParser.parseZonedDecimal("00000001940A", 2))
                .isEqualByComparingTo(new BigDecimal("194.01"));
        assertThat(CobolFixedWidthParser.parseZonedDecimal("00000001940I", 2))
                .isEqualByComparingTo(new BigDecimal("194.09"));
        assertThat(CobolFixedWidthParser.parseZonedDecimal("00000001940}", 2))
                .isEqualByComparingTo(new BigDecimal("-194.00"));
        assertThat(CobolFixedWidthParser.parseZonedDecimal("00000001940J", 2))
                .isEqualByComparingTo(new BigDecimal("-194.01"));
        assertThat(CobolFixedWidthParser.parseZonedDecimal("00150{", 2))
                .isEqualByComparingTo(new BigDecimal("15.00"));
    }

    @Test
    void parseAccount_parsesSampleAcctdataLine() {
        String line = "00000000001Y00000001940{00000020200{00000010200{2014-11-202025-05-202025-05-2000000000000{00000000000{A000000000";
        Account acct = CobolFixedWidthParser.parseAccount(line);

        assertThat(acct.getAcctId()).isEqualTo(1L);
        assertThat(acct.getActiveStatus()).isEqualTo("Y");
        assertThat(acct.getCurrBal()).isEqualByComparingTo("194.00");
        assertThat(acct.getCreditLimit()).isEqualByComparingTo("2020.00");
        assertThat(acct.getCashCreditLimit()).isEqualByComparingTo("1020.00");
        assertThat(acct.getOpenDate()).isEqualTo(LocalDate.of(2014, 11, 20));
        assertThat(acct.getExpirationDate()).isEqualTo(LocalDate.of(2025, 5, 20));
        assertThat(acct.getReissueDate()).isEqualTo(LocalDate.of(2025, 5, 20));
        assertThat(acct.getCurrCycCredit()).isEqualByComparingTo("0.00");
        assertThat(acct.getCurrCycDebit()).isEqualByComparingTo("0.00");
        assertThat(acct.getGroupId()).isEqualTo("A000000000");
    }

    @Test
    void parseCustomerAndXrefAndDiscGrp_parsesSampleLines() {
        String custLine = "000000001Immanuel                 Madeline                 Kessler                  618 Deshaun Route                                 Apt. 802                                          Altenwerthshire                                   NCUSA12546     (908)119-8310  (373)693-8684  020973888000000000000493684371961-06-080053581756Y274";
        Customer c = CobolFixedWidthParser.parseCustomer(custLine);
        assertThat(c.getCustId()).isEqualTo(1L);
        assertThat(c.getFirstName()).isEqualTo("Immanuel");
        assertThat(c.getLastName()).isEqualTo("Kessler");
        assertThat(c.getAddrStateCd()).isEqualTo("NC");
        assertThat(c.getSsn()).isEqualTo("020973888");
        assertThat(c.getDob()).isEqualTo(LocalDate.of(1961, 6, 8));
        assertThat(c.getFicoCreditScore()).isEqualTo(274);

        CardXref xref = CobolFixedWidthParser.parseCardXref("092387719324733000000000200000000002");
        assertThat(xref.getCardNum()).isEqualTo("0923877193247330");
        assertThat(xref.getCustId()).isEqualTo(2L);
        assertThat(xref.getAcctId()).isEqualTo(2L);

        DisclosureGroup dg = CobolFixedWidthParser.parseDisclosureGroup("A00000000001000100150{0000000000000000000000000000");
        assertThat(dg.getId().getAcctGroupId()).isEqualTo("A000000000");
        assertThat(dg.getId().getTranTypeCd()).isEqualTo("01");
        assertThat(dg.getId().getTranCatCd()).isEqualTo(1);
        assertThat(dg.getIntRate()).isEqualByComparingTo("15.00");
    }
}

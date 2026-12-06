package com.carddemo.account.loader;

import com.carddemo.account.repository.AccountRepository;
import com.carddemo.account.repository.CardRepository;
import com.carddemo.account.repository.CardXrefRepository;
import com.carddemo.account.repository.CustomerRepository;
import com.carddemo.account.repository.DisclosureGroupRepository;
import com.carddemo.account.repository.TransactionCategoryBalanceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Loads CardDemo ASCII sample datasets from app/data/ASCII into JPA tables.
 * Can be run on startup (carddemo.data.load-on-startup=true) or invoked directly in tests.
 */
@Component
public class SampleDataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SampleDataLoader.class);

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final CardXrefRepository cardXrefRepository;
    private final CardRepository cardRepository;
    private final TransactionCategoryBalanceRepository tcatBalRepository;
    private final DisclosureGroupRepository disclosureGroupRepository;

    private final boolean loadOnStartup;
    private final String asciiDir;

    public SampleDataLoader(
            AccountRepository accountRepository,
            CustomerRepository customerRepository,
            CardXrefRepository cardXrefRepository,
            CardRepository cardRepository,
            TransactionCategoryBalanceRepository tcatBalRepository,
            DisclosureGroupRepository disclosureGroupRepository,
            @Value("${carddemo.data.load-on-startup:false}") boolean loadOnStartup,
            @Value("${carddemo.data.ascii-dir:../app/data/ASCII}") String asciiDir) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.cardXrefRepository = cardXrefRepository;
        this.cardRepository = cardRepository;
        this.tcatBalRepository = tcatBalRepository;
        this.disclosureGroupRepository = disclosureGroupRepository;
        this.loadOnStartup = loadOnStartup;
        this.asciiDir = asciiDir;
    }

    @Override
    public void run(String... args) throws Exception {
        if (loadOnStartup) {
            Path dir = Path.of(asciiDir);
            if (Files.isDirectory(dir)) {
                loadAllFromDirectory(dir);
            } else {
                log.warn("Configured ASCII data directory does not exist: {}", dir.toAbsolutePath());
            }
        }
    }

    @Transactional
    public void loadAllFromDirectory(Path asciiDir) throws IOException {
        loadAccounts(asciiDir.resolve("acctdata.txt"));
        loadCustomers(asciiDir.resolve("custdata.txt"));
        loadCardXrefs(asciiDir.resolve("cardxref.txt"));
        loadCards(asciiDir.resolve("carddata.txt"));
        loadTranCatBals(asciiDir.resolve("tcatbal.txt"));
        loadDisclosureGroups(asciiDir.resolve("discgrp.txt"));
    }

    public int loadAccounts(Path file) throws IOException {
        List<String> lines = readNonBlankLines(file);
        accountRepository.saveAll(lines.stream().map(CobolFixedWidthParser::parseAccount).toList());
        return lines.size();
    }

    public int loadCustomers(Path file) throws IOException {
        List<String> lines = readNonBlankLines(file);
        customerRepository.saveAll(lines.stream().map(CobolFixedWidthParser::parseCustomer).toList());
        return lines.size();
    }

    public int loadCardXrefs(Path file) throws IOException {
        List<String> lines = readNonBlankLines(file);
        cardXrefRepository.saveAll(lines.stream().map(CobolFixedWidthParser::parseCardXref).toList());
        return lines.size();
    }

    public int loadCards(Path file) throws IOException {
        List<String> lines = readNonBlankLines(file);
        cardRepository.saveAll(lines.stream().map(CobolFixedWidthParser::parseCard).toList());
        return lines.size();
    }

    public int loadTranCatBals(Path file) throws IOException {
        List<String> lines = readNonBlankLines(file);
        tcatBalRepository.saveAll(lines.stream().map(CobolFixedWidthParser::parseTranCatBal).toList());
        return lines.size();
    }

    public int loadDisclosureGroups(Path file) throws IOException {
        List<String> lines = readNonBlankLines(file);
        disclosureGroupRepository.saveAll(lines.stream().map(CobolFixedWidthParser::parseDisclosureGroup).toList());
        return lines.size();
    }

    private List<String> readNonBlankLines(Path file) throws IOException {
        if (!Files.exists(file)) {
            return List.of();
        }
        return Files.readAllLines(file, StandardCharsets.UTF_8).stream()
                .filter(l -> !l.isBlank())
                .toList();
    }
}

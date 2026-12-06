package com.carddemo.account.controller;

import com.carddemo.account.dto.AccountUpdateRequest;
import com.carddemo.account.dto.AccountViewResponse;
import com.carddemo.account.service.AccountUpdateService;
import com.carddemo.account.service.AccountViewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST API replacing CICS online transactions:
 * - GET  /api/accounts/{id} -> COACTVWC (CAVW)
 * - PUT  /api/accounts/{id} -> COACTUPC (CAUP)
 */
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountViewService accountViewService;
    private final AccountUpdateService accountUpdateService;

    public AccountController(
            AccountViewService accountViewService,
            AccountUpdateService accountUpdateService) {
        this.accountViewService = accountViewService;
        this.accountUpdateService = accountUpdateService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountViewResponse> getAccount(@PathVariable("id") String id) {
        return ResponseEntity.ok(accountViewService.getAccountView(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AccountViewResponse> updateAccount(
            @PathVariable("id") String id,
            @RequestBody AccountUpdateRequest request) {
        return ResponseEntity.ok(accountUpdateService.updateAccount(id, request));
    }
}

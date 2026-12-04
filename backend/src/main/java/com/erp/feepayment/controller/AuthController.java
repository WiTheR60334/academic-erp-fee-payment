package com.erp.feepayment.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Since authentication is stateless JWT (no server-side session), logout is
 * effected by the frontend discarding its stored token. This endpoint exists
 * so the frontend has a single explicit call to make, and so server-side
 * auditing/logging of logout events can be added later without a client
 * change.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.ok().build();
    }
}

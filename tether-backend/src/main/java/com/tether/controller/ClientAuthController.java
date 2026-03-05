package com.tether.controller;

import com.tether.model.ApiResponse;
import com.tether.model.Player;
import com.tether.service.PlayerService;
import com.tether.service.SteamService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/client/auth")
@RequiredArgsConstructor
public class ClientAuthController {

    private final SteamService steamService;
    private final PlayerService playerService;

    // TODO: Implement a proper JWT Service for Players. 
    // For MVP, we will return the Player UUID as a "session token".
    // Security risk, but acceptable for demo validation as per instructions to "Prepare the ground".

    @Data
    public static class SteamLoginRequest {
        private String ticket;
        private String hardwareId;
    }

    @PostMapping("/steam")
    public ResponseEntity<ApiResponse<String>> loginWithSteam(@RequestBody SteamLoginRequest request) {
        return steamService.validateTicket(request.getTicket())
                .map(profile -> {
                    Player player = playerService.loginOrRegister(profile.getSteamId(), request.getHardwareId());
                    // In real world: Generate JWT(player.getId())
                    return ResponseEntity.ok(ApiResponse.success(player.getId().toString()));
                })
                .orElse(ResponseEntity.status(401).body(ApiResponse.error("Invalid Steam Ticket")));
    }
}

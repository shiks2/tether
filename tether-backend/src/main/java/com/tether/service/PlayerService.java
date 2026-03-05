package com.tether.service;

import com.tether.model.Player;
import com.tether.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PlayerService {

    private final PlayerRepository playerRepository;

    @Transactional
    public Player loginOrRegister(String steamId, String hardwareIdHash) {
        return playerRepository.findBySteamId(steamId)
                .map(player -> {
                    player.setHardwareIdHash(hardwareIdHash);
                    player.setLastLogin(java.time.LocalDateTime.now());
                    return playerRepository.save(player);
                })
                .orElseGet(() -> {
                    Player newPlayer = new Player();
                    newPlayer.setSteamId(steamId);
                    newPlayer.setHardwareIdHash(hardwareIdHash);
                    newPlayer.setLastLogin(java.time.LocalDateTime.now());
                    return playerRepository.save(newPlayer);
                });
    }
}

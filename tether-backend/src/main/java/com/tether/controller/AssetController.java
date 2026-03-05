package com.tether.controller;

import com.tether.model.ApiResponse;
import com.tether.model.AssetDto;
import com.tether.model.LogicAsset;
import com.tether.model.Player;
import com.tether.model.Project;
import com.tether.repository.LogicAssetRepository;
import com.tether.repository.PlayerRepository;
import com.tether.repository.ProjectRepository;
import com.tether.service.EncryptionService;
import com.tether.service.SteamService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class AssetController {

    private final LogicAssetRepository logicAssetRepository;
    private final ProjectRepository projectRepository;
    private final PlayerRepository playerRepository;
    private final EncryptionService encryptionService;
    private final SteamService steamService;

    // Admin Upload
    @PostMapping("/admin/assets")
    public ResponseEntity<ApiResponse<String>> uploadAsset(
            @RequestParam UUID projectId,
            @RequestBody AssetDto.UploadRequest request) {
        
        try {
            Project project = projectRepository.findById(projectId)
                    .orElseThrow(() -> new RuntimeException("Project not found"));

            String encryptedPayload = encryptionService.encrypt(request.getPayload());

            LogicAsset asset = logicAssetRepository.findByProjectIdAndAssetId(projectId, request.getAssetId())
                    .orElse(new LogicAsset());
            
            asset.setProject(project);
            asset.setAssetId(request.getAssetId());
            asset.setPayload(encryptedPayload);
            asset.setRequiredDlcId(request.getRequiredDlcId());
            
            logicAssetRepository.save(asset);
            
            return ResponseEntity.ok(ApiResponse.success("Asset uploaded successfully"));
        } catch (Exception e) {
            log.error("Error uploading asset", e);
            return ResponseEntity.status(500).body(ApiResponse.error("Encryption failed"));
        }
    }

    // Client Fetch
    @GetMapping("/client/assets/{assetId}")
    public ResponseEntity<ApiResponse<String>> getAsset(
            @PathVariable String assetId,
            @RequestHeader("X-PLAYER-TOKEN") String playerToken) { // Simulating Player Session
        
        // In real app: Validate JWT
        UUID playerId;
        try {
            playerId = UUID.fromString(playerToken);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(401).body(ApiResponse.error("Invalid Player Token"));
        }

        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new RuntimeException("Player not found"));
        
        // We'll assume for MVP we are querying for the Project linked to the API Key in the Context,
        // BUT logic assets are Project specific.
        // Wait, the client request has the X-API-KEY which identifies the Project.
        // We need to retrieve that Project to find the right asset.
        
        // Assuming ApiKeyAuthFilter set the Authentication
        Project project = (Project) org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        LogicAsset asset = logicAssetRepository.findByProjectIdAndAssetId(project.getId(), assetId)
                .orElseThrow(() -> new RuntimeException("Asset not found"));

        // License Check
        if (asset.getRequiredDlcId() != null) {
            boolean ownsDlc = steamService.checkDlc(player.getSteamId(), asset.getRequiredDlcId());
            if (!ownsDlc) {
                return ResponseEntity.status(403).body(ApiResponse.error("License Verification Failed: DLC Required"));
            }
        }

        // Return Encrypted Payload (Client decrypts)
        return ResponseEntity.ok(ApiResponse.success(asset.getPayload()));
    }
}

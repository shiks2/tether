package com.tether.model;

import lombok.Data;

public class AssetDto {
    
    @Data
    public static class UploadRequest {
        private String assetId;
        private String payload; // Raw text to be encrypted
        private String requiredDlcId;
    }
}

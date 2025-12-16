package com.marketingkit.linkgo.infrastructure.db.dto;

/**
 * packageName com.marketingkit.linkgo.infrastructure.db.dto
 *
 * @author allen.lee
 * @className EncryptResult
 * @date 2025/4/18
 * @description TODO
 */
public class EncryptResult {
    private String md5;
    private String sha256;

    public EncryptResult(String md5, String sha256) {
        this.md5 = md5;
        this.sha256 = sha256;
    }

    public String getMd5() {
        return md5;
    }

    public void setMd5(String md5) {
        this.md5 = md5;
    }

    public String getSha256() {
        return sha256;
    }

    public void setSha256(String sha256) {
        this.sha256 = sha256;
    }

    @Override
    public String toString() {
        return "EncryptResult{" +
                "md5='" + md5 + '\'' +
                ", sha256='" + sha256 + '\'' +
                '}';
    }
}

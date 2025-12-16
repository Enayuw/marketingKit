package com.marketingkit.linkgo.domain.service.grpc;

public interface DecryptGrpcClient {
    String query(String param, String type, String alogrithm, String swiftNumber);
}

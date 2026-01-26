package com.marketingkit.linkgo.infrastructure.service.http;

import com.alibaba.fastjson.JSON;
import com.marketingkit.common.enums.AlarmSendCodeEnum;
import com.marketingkit.common.utils.AlertLog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthScheme;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.ChallengeState;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.AuthCache;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.HttpClient;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.protocol.ClientContext;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.auth.BasicScheme;
import org.apache.http.impl.client.*;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.protocol.BasicHttpContext;
import org.apache.http.protocol.HttpContext;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cglib.beans.BeanMap;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.util.HashMap;

/**
 * @ClassName HttpProxyClient
 * @Date 2025/11/5
 */
@Service
@Slf4j
public class HttpProxyClient {

    private static final String CHARSET_UTF8 = "UTF-8";
    @Value("${otherConfig.proxy.proxy_host:00}")
    private String proxyHost;
    @Value("${otherConfig.proxy.proxy_host_zw:00}")
    private String proxyHostZW;
    @Value("${otherConfig.proxy.proxy_port:00}")
    private int proxyPort;
    @Value("${otherConfig.proxy.proxy_username:00}")
    private String userName;
    @Value("${otherConfig.proxy.proxy_password:00}")
    private String password;
    private static final PoolingHttpClientConnectionManager HTTP_CLIENT_POOL = new PoolingHttpClientConnectionManager();

    static {
        HTTP_CLIENT_POOL.setMaxTotal(5000);
        HTTP_CLIENT_POOL.setDefaultMaxPerRoute(500);
    }

    public HashMap<String, String> sendByCode(Object param, String url, Boolean isPorxy, String mediaType) {
        return sendByCode(param, url, isPorxy, mediaType, null);
    }

    /**
     * Send POST request with JSON string parameter, support proxy
     * This method is specifically for sending already-serialized JSON strings
     *
     * @param jsonParam  JSON parameter string (already serialized)
     * @param url        Request URL
     * @param isProxy    Whether to access via proxy
     * @return Response map with httpcode and content
     */
    public HashMap<String, String> sendPostRequestWithProxy(String jsonParam, String url, Boolean isProxy) {
        HttpClient httpClient = getHttpClient(isProxy, null);
        HashMap<String, String> res = new HashMap<>();
        try {
            HttpPost post = new HttpPost(url);
            StringEntity requestEntity = new StringEntity(jsonParam, CHARSET_UTF8);
            post.setEntity(requestEntity);
            post.setHeader("content-type", MediaType.APPLICATION_JSON_UTF8_VALUE);
            RequestConfig requestConfig = getRequestConfig(isProxy, 10000, null);
            post.setConfig(requestConfig);
            
            HttpResponse response;
            if (isProxy) {
                AuthCache authCache = new BasicAuthCache();
                AuthScheme authScheme = new BasicScheme(ChallengeState.PROXY);
                authCache.put(new HttpHost(proxyHost, proxyPort), authScheme);
                HttpContext httpContext = new BasicHttpContext();
                httpContext.setAttribute(ClientContext.AUTH_CACHE, authCache);
                response = httpClient.execute(post, httpContext);
            } else {
                response = httpClient.execute(post);
            }
            
            int statusCode = response.getStatusLine().getStatusCode();
            res.put("httpcode", String.valueOf(statusCode));
            String result = EntityUtils.toString(response.getEntity(), CHARSET_UTF8);
            res.put("content", result);
            post.releaseConnection();
        } catch (Exception e) {
            log.error("url={} param={}", url, jsonParam, e);
            res.put("content", e.getMessage());
        }
        return res;
    }

    public HashMap<String, String> sendByCodeWithLogWithHeader(Object param, String url, Boolean isPorxy, String mediaType, Header[] headers) {
        return sendByCodePoolWithHeader(param, url, isPorxy, mediaType, headers);
    }

    /**
     * Core method for invoking interfaces
     *
     * @param param      Parameter
     * @param url        Request URL
     * @param isProxy    Whether to access via proxy
     * @param mediaType  Data format
     * @param proxyType  Proxy data center: 1-Zhaowei proxy; 2-Yizhuang proxy
     * @return
     */
    private HashMap<String, String> sendByCode(Object param, String url, Boolean isProxy, String mediaType, Integer proxyType) {
        HttpClient httpClient = getHttpClient(isProxy, proxyType);
        HashMap<String, String> res = new HashMap<>();
        try {
            HttpPost post = new HttpPost(url);
            HttpEntity requestEntity = null;
            if (mediaType.equals(MediaType.APPLICATION_JSON_UTF8_VALUE)) {
                String s = JSON.toJSONString(param);
                requestEntity = new StringEntity(s, CHARSET_UTF8);
            } else if (mediaType.equals(MediaType.APPLICATION_FORM_URLENCODED_VALUE)) {
                StringBuilder paramStr = new StringBuilder();
                BeanMap beanMap = BeanMap.create(param);
                for (Object o : beanMap.keySet()) {
                    Object value = beanMap.get(o);
                    if (value != null) {
                        paramStr.append(String.format("%s=%s&", o.toString(), URLEncoder.encode(beanMap.get(o).toString(), "utf-8")));
                    }
                }
                requestEntity = new StringEntity(paramStr.toString(), CHARSET_UTF8);
            } else {
                throw new RuntimeException("Unsupported request type");
            }
            post.setEntity(requestEntity);
            post.setHeader("content-type", mediaType);
            RequestConfig requestConfig = getRequestConfig(isProxy, 10000, proxyType);
            post.setConfig(requestConfig);
            HttpResponse response = null;
            if (isProxy) {
                AuthCache authCache = new BasicAuthCache();
                AuthScheme authScheme = new BasicScheme(ChallengeState.PROXY);
                authCache.put(new HttpHost(Integer.valueOf(1).equals(proxyType) ? proxyHostZW : proxyHost, proxyPort), authScheme);
                HttpContext httpContext = new BasicHttpContext();
                httpContext.setAttribute(ClientContext.AUTH_CACHE, authCache);
                response = httpClient.execute(post, httpContext);
            } else {
                response = httpClient.execute(post);
            }
            int statusCode = response.getStatusLine().getStatusCode();
            res.put("httpcode", String.valueOf(statusCode));
            String result = EntityUtils.toString(response.getEntity(), CHARSET_UTF8);
            res.put("content", result);
            post.releaseConnection();
        } catch (Exception e) {
            log.error("url={} param={}", url, param, e);
            res.put("content", e.getMessage());
        }
        return res;
    }

    private HashMap<String, String> sendByCodePoolWithHeader(Object param, String url, Boolean isPorxy, String mediaType, Header[] headers) {
        HttpClient httpClient = getHttpClientInner(isPorxy);
        HashMap<String, String> res = new HashMap<>();
        try {
            HttpPost post = new HttpPost(url);
            HttpEntity requestEntity = null;
            if (mediaType.equals(MediaType.APPLICATION_JSON_UTF8_VALUE)) {
                String s = param.toString();
                requestEntity = new StringEntity(s, CHARSET_UTF8);
            } else if (mediaType.equals(MediaType.APPLICATION_FORM_URLENCODED_VALUE)) {
                StringBuilder paramStr = new StringBuilder();
                BeanMap beanMap = BeanMap.create(param);
                for (Object o : beanMap.keySet()) {
                    paramStr.append(String.format("%s=%s&", o.toString(), URLEncoder.encode(beanMap.get(o).toString(), "utf-8")));
                }
                requestEntity = new StringEntity(paramStr.toString(), CHARSET_UTF8);
            } else {
                throw new RuntimeException("Unsupported request type");
            }
            post.setEntity(requestEntity);
            post.setHeaders(headers);
            RequestConfig requestConfig = getRequestConfig(isPorxy, 20000, null);
            post.setConfig(requestConfig);
            HttpResponse response = null;
            if (isPorxy) {
                AuthCache authCache = new BasicAuthCache();
                AuthScheme authScheme = new BasicScheme(ChallengeState.PROXY);
                authCache.put(new HttpHost(proxyHost, proxyPort), authScheme);
                HttpContext httpContext = new BasicHttpContext();
                httpContext.setAttribute(ClientContext.AUTH_CACHE, authCache);
                response = httpClient.execute(post, httpContext);
            } else {
                response = httpClient.execute(post);
            }
            Long end = System.currentTimeMillis();
            int statusCode = response.getStatusLine().getStatusCode();
            res.put("httpcode", String.valueOf(statusCode));
            String result = EntityUtils.toString(response.getEntity(), CHARSET_UTF8);
            res.put("content", result);
            post.releaseConnection();
        } catch (Exception e) {
            log.error("url={} param={}", url, param, e);
            res.put("content", e.getMessage());
        }
        return res;
    }

    /**
     * Get httpClient
     *
     * @param isProxy Whether proxy
     * @return HttpClient httpClient
     */
    public HttpClient getHttpClient(Boolean isProxy, Integer proxyType) {
        if (isProxy) {
            if (Integer.valueOf(1).equals(proxyType)) {
                return getHttpClientZw();
            } else {
                return getHttpClientSimple();
            }
        } else {
            CloseableHttpClient httpClient = HttpClientBuilder.create().setConnectionManager(HTTP_CLIENT_POOL).build();
            return httpClient;
        }
    }

    public HttpClient getHttpClientZw() {
        // Set proxy HttpHost
        HttpHost proxy = new HttpHost(proxyHostZW, proxyPort);
        // Set authentication
        CredentialsProvider provider = new BasicCredentialsProvider();

        provider.setCredentials(new AuthScope(proxy), new UsernamePasswordCredentials(userName, password));

        CloseableHttpClient httpClient = HttpClients.custom().setDefaultCredentialsProvider(provider).build();

        return httpClient;
    }

    public HttpClient getHttpClientSimple() {
        // Set proxy HttpHost
        HttpHost proxy = new HttpHost(proxyHost, proxyPort);
        // Set authentication
        CredentialsProvider provider = new BasicCredentialsProvider();

        provider.setCredentials(new AuthScope(proxy), new UsernamePasswordCredentials(userName, password));

        CloseableHttpClient httpClient = HttpClients.custom().setDefaultCredentialsProvider(provider).build();

        return httpClient;
    }

    public HttpClient getHttpClientInner(Boolean isProxy) {
        if (isProxy) {
            // Set proxy HttpHost
            HttpHost proxy = new HttpHost(proxyHost, proxyPort);
            // Set authentication
            CredentialsProvider provider = new BasicCredentialsProvider();
            provider.setCredentials(new AuthScope(proxy), new UsernamePasswordCredentials(userName, password));
            CloseableHttpClient httpClient = HttpClients.custom()
                    .setConnectionManager(HTTP_CLIENT_POOL)
                    .setDefaultCredentialsProvider(provider)
                    .build();
            return httpClient;
        } else {
            CloseableHttpClient httpClient = HttpClientBuilder.create().setConnectionManager(HTTP_CLIENT_POOL).build();
            return httpClient;
        }
    }

    public RequestConfig getRequestConfig(Boolean isProxy, Integer sockTimeout, Integer proxyType) {
        if (isProxy) {
            return RequestConfig.custom()
                    .setSocketTimeout(sockTimeout)
                    .setConnectTimeout(5000)
                    .setProxy(new HttpHost(Integer.valueOf(1).equals(proxyType) ? proxyHostZW : proxyHost, proxyPort))
                    .setConnectionRequestTimeout(5000)
                    .build();
        } else {
            return RequestConfig.custom()
                    .setSocketTimeout(sockTimeout)
                    .setConnectTimeout(1000)
                    .setConnectionRequestTimeout(1000)
                    .build();
        }
    }

    public RequestConfig getRequestConfig(Boolean isProxy, Integer sockTimeout, Integer connectTimeout, Integer proxyType) {
        if (isProxy) {
            return RequestConfig.custom()
                    .setSocketTimeout(sockTimeout)
                    .setConnectTimeout(5000)
                    .setProxy(new HttpHost(Integer.valueOf(1).equals(proxyType) ? proxyHostZW : proxyHost, proxyPort))
                    .setConnectionRequestTimeout(5000)
                    .build();
        } else {
            return RequestConfig.custom()
                    .setSocketTimeout(sockTimeout)
                    .setConnectTimeout(connectTimeout)
                    .setConnectionRequestTimeout(1000)
                    .build();
        }
    }

    public HashMap<String, String> get(String uri, Boolean isPorxy, String charset) {
        HashMap<String, String> res = new HashMap<>();
        HttpClient httpClient = getHttpClientInner(isPorxy);
        if (StringUtils.isEmpty(charset)) {
            charset = CHARSET_UTF8;
        }
        try {
            HttpGet httpGet = new HttpGet(uri);
            RequestConfig requestConfig = getRequestConfig(isPorxy, 10000, 3000,null);
            httpGet.setConfig(requestConfig);
            log.warn("Request url={},proxy={}", httpGet.getURI().toString(),isPorxy);
            HttpResponse response = httpClient.execute(httpGet);
            int statusCode = response.getStatusLine().getStatusCode();
            res.put("httpcode", String.valueOf(statusCode));
            //toString method has issues and cannot handle encoding conversion
            //String result = EntityUtils.toString(response.getEntity(), CHARSET_UTF8);
            byte[] responseBodyBytes = EntityUtils.toByteArray(response.getEntity());
            String result = new String(responseBodyBytes, Charset.forName(charset));
            res.put("content", result);
        } catch (Exception e) {
            log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.INTERFACE_ERROR.getCode(), "url=" + uri), e);
            res.put("content", e.getMessage());
        }
        return res;
    }

}

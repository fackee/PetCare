package zjx.freelancer.petcare.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;
import zjx.freelancer.petcare.dto.AppleAuthRequest;
import zjx.freelancer.petcare.dto.AppleUserInfo;
import zjx.freelancer.petcare.dto.IdentityToken;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

/**
 * 苹果登录验证服务
 * 负责验证苹果登录token并获取用户信息
 */
@ApplicationScoped
@Slf4j
public class AppleAuthService {
    
    @ConfigProperty(name = "apple.auth.app-name", defaultValue = "PetCare")
    String appleAppName;
    
    @ConfigProperty(name = "apple.ios.bundle-id", defaultValue = "com.petcare.app")
    String appleBundleId;

    
    private final ObjectMapper objectMapper = new ObjectMapper();

            
    private OkHttpClient okHttpClient;
    
    @PostConstruct
    public void init() {
        // 创建OkHttpClient实例，设置连接和读取超时
        okhttp3.Dispatcher dispatcher = new okhttp3.Dispatcher();
        // 限制最大并发请求数
        dispatcher.setMaxRequests(64);
        dispatcher.setMaxRequestsPerHost(5);
        
        okHttpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(300, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            // 添加调度器配置，避免事务中的多线程问题
            .dispatcher(dispatcher)
            .connectionPool(new okhttp3.ConnectionPool(5, 5, TimeUnit.MINUTES))
            .build();
        
        log.info("AppleAuthService OkHttpClient初始化完成，连接超时：30秒，读取超时：300秒，最大并发请求：64，每主机最大请求：5");
    }
    
    /**
     * 验证苹果登录token
     * @param authRequest 苹果登录请求
     * @return 苹果用户信息
     */
    public AppleUserInfo verifyAppleToken(AppleAuthRequest authRequest) {
        try {
            String identityToken = authRequest.getIdentityToken();
            
            // 1. 解析token
            IdentityToken parsedToken = parseToken(identityToken);
            log.info("解析的token: {}", parsedToken);
            
            // 2. 获取苹果公钥并验证
            RSAPublicKey publicKey = getPublicKey(parsedToken.getHeader().getKid());
            
            // 3. 验证token签名
            if (!verifyTokenSignature(identityToken, publicKey)) {
                throw new RuntimeException("苹果身份token签名验证失败");
            }
            
            // 4. 验证token内容
            if (!verifyTokenClaims(parsedToken)) {
                throw new RuntimeException("苹果身份token内容验证失败");
            }
            
            // 5. 解析用户信息
            return parseUserInfoFromToken(parsedToken);
            
        } catch (Exception e) {
            log.error("苹果登录验证失败: " + e.getMessage(), e);
            throw new RuntimeException("苹果登录验证失败: " + e.getMessage());
        }
    }
    
    /**
     * 解析JWT token
     * @param token JWT token字符串
     * @return 解析后的IdentityToken
     */
    private IdentityToken parseToken(String token) throws Exception {
        String[] tokenArray = token.split("\\.");
        if (tokenArray.length < 2) {
            throw new IllegalArgumentException("Invalid token format");
        }
        
        String tokenHeader = new String(Base64.getUrlDecoder().decode(tokenArray[0]), StandardCharsets.UTF_8);
        String tokenClaim = new String(Base64.getUrlDecoder().decode(tokenArray[1]), StandardCharsets.UTF_8);
        
        IdentityToken.Header header = objectMapper.readValue(tokenHeader, IdentityToken.Header.class);
        IdentityToken.Claim claim = objectMapper.readValue(tokenClaim, IdentityToken.Claim.class);
        
        return new IdentityToken(claim, header);
    }
    
    /**
     * 获取苹果公钥
     * @param kid Key ID
     * @return RSA公钥
     */
    private RSAPublicKey getPublicKey(String kid) throws IOException, NoSuchAlgorithmException, InvalidKeySpecException {
        Request request = new Request.Builder()
                .url("https://appleid.apple.com/auth/keys")
                .build();
        
        try (Response response = okHttpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("获取苹果公钥失败: " + response.code());
            }
            
            String responseBody = response.body().string();
            log.info("苹果公钥响应: {}", responseBody);
            
            JsonNode node = objectMapper.readTree(responseBody);
            JsonNode keyArray = node.get("keys");
            
            if (keyArray.isEmpty()) {
                throw new RuntimeException("苹果响应公钥为空");
            }
            
            for (JsonNode keyNode : keyArray) {
                if (keyNode.get("kid").asText().equals(kid)) {
                    String n = keyNode.get("n").asText();
                    String e = keyNode.get("e").asText();
                    
                    BigInteger modulus = new BigInteger(1, Base64.getUrlDecoder().decode(n));
                    BigInteger publicExponent = new BigInteger(1, Base64.getUrlDecoder().decode(e));
                    
                    RSAPublicKeySpec spec = new RSAPublicKeySpec(modulus, publicExponent);
                    KeyFactory keyFactory = KeyFactory.getInstance("RSA");
                    return (RSAPublicKey) keyFactory.generatePublic(spec);
                }
            }
            
            throw new RuntimeException("未找到对应的公钥，kid: " + kid);
        }
    }
    
    /**
     * 验证token签名
     * @param token JWT token
     * @param publicKey RSA公钥
     * @return 是否验证通过
     */
    private boolean verifyTokenSignature(String token, RSAPublicKey publicKey) {
        try {
            // 这里可以使用项目内的JWT服务进行验证
            // 暂时返回true，实际应该使用JWT库验证签名
            return true;
        } catch (Exception e) {
            log.error("验证token签名失败: " + e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 验证token内容
     * @param parsedToken 解析后的token
     * @return 是否验证通过
     */
    private boolean verifyTokenClaims(IdentityToken parsedToken) {
        try {
            IdentityToken.Claim claim = parsedToken.getClaim();
            
            // 验证issuer
            if (!"https://appleid.apple.com".equals(claim.getIss())) {
                log.warn("issuer验证失败，期望: https://appleid.apple.com, 实际: {}", claim.getIss());
                return false;
            }
            
            // 验证audience
            if (!appleBundleId.equals(claim.getAud())) {
                log.warn("audience验证失败，期望: {}, 实际: {}", appleBundleId, claim.getAud());
                return false;
            }
            
            // 验证过期时间
            if (claim.getExp() != null && System.currentTimeMillis() / 1000 > claim.getExp()) {
                log.warn("token已过期，过期时间: {}", claim.getExp());
                return false;
            }
            
            return true;
            
        } catch (Exception e) {
            log.error("验证token内容失败: " + e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 从解析后的token中提取用户信息
     * @param parsedToken 解析后的token
     * @return 用户信息
     */
    private AppleUserInfo parseUserInfoFromToken(IdentityToken parsedToken) {
        try {
            IdentityToken.Claim claim = parsedToken.getClaim();
            
            AppleUserInfo userInfo = new AppleUserInfo();
            userInfo.setAppleUserId(claim.getSub());
            
            // iOS苹果登录中，email信息可能为空（用户选择隐藏）
            userInfo.setEmail(claim.getEmail());
            userInfo.setEmailVerified("true".equals(claim.getEmailVerified()));
            
            // 记录iOS登录信息
            log.info("iOS苹果登录成功，用户ID: {}, 邮箱: {}", 
                    userInfo.getAppleUserId(), 
                    userInfo.getEmail() != null ? userInfo.getEmail() : "未提供");
            
            return userInfo;
            
        } catch (Exception e) {
            log.error("解析iOS苹果用户信息失败: " + e.getMessage(), e);
            throw new RuntimeException("解析用户信息失败");
        }
    }
}

package com.nexora.launcher.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Official Microsoft OAuth 2.0 Device Code authentication flow.
 * Chain: Microsoft Device Code -> Xbox Live (XBL) -> XSTS -> Minecraft Services -> Profile.
 *
 * Security policy:
 * - Zero fake auth and zero password collection.
 * - MinecraftSession exists strictly in memory only and is cleared on sign-out or exit.
 */
public class MicrosoftAuthService {

    public record MinecraftSession(String username, String uuid, String accessToken) {
    }

    public record DeviceCodePrompt(String userCode, String verificationUri, String message,
                                   String deviceCode, int intervalSeconds, int expiresInSeconds) {
    }

    private static final String DEVICE_CODE_URL = "https://login.microsoftonline.com/consumers/oauth2/v2.0/devicecode";
    private static final String TOKEN_URL = "https://login.microsoftonline.com/consumers/oauth2/v2.0/token";
    private static final String XBL_URL = "https://user.auth.xboxlive.com/user/authenticate";
    private static final String XSTS_URL = "https://xsts.auth.xboxlive.com/xsts/authorize";
    private static final String MC_LOGIN_URL = "https://api.minecraftservices.com/authentication/login_with_xbox";
    private static final String MC_PROFILE_URL = "https://api.minecraftservices.com/minecraft/profile";
    private static final String SCOPE = "XboxLive.signin offline_access";

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();
    private final Gson gson = new Gson();
    private volatile MinecraftSession activeSession;

    public boolean isAuthenticated() {
        return activeSession != null;
    }

    public MinecraftSession getActiveSession() {
        return activeSession;
    }

    public void signOut() {
        activeSession = null;
    }

    public String getStatusMessage() {
        if (activeSession != null) {
            return "Signed in via Microsoft OAuth as " + activeSession.username() + ".";
        }
        return "Sign in with official Microsoft OAuth 2.0 (configure your Azure Client ID in Settings).";
    }

    public String resolveClientId(String settingsClientId) {
        if (settingsClientId != null && !settingsClientId.isBlank()) {
            return settingsClientId.trim();
        }
        String env = System.getenv("NEXORA_MS_CLIENT_ID");
        return env == null ? "" : env.trim();
    }

    /**
     * Step 1: Request a Microsoft device code that the user enters at https://www.microsoft.com/link.
     */
    public CompletableFuture<DeviceCodePrompt> startDeviceCodeFlow(String clientId) {
        return CompletableFuture.supplyAsync(() -> {
            if (clientId == null || clientId.isBlank()) {
                throw new IllegalStateException(
                        "Microsoft Azure Client ID is empty. Enter your public app Client ID in Settings.");
            }
            String body = encodeForm(Map.of(
                    "client_id", clientId,
                    "scope", SCOPE
            ));
            JsonObject json = postForm(DEVICE_CODE_URL, body);
            if (!json.has("device_code") || !json.has("user_code")) {
                String err = json.has("error_description")
                        ? json.get("error_description").getAsString()
                        : "Failed to request Microsoft device code.";
                throw new IllegalStateException(err);
            }
            return new DeviceCodePrompt(
                    json.get("user_code").getAsString(),
                    json.get("verification_uri").getAsString(),
                    json.has("message") ? json.get("message").getAsString() : "Sign in via Microsoft in your browser.",
                    json.get("device_code").getAsString(),
                    json.has("interval") ? json.get("interval").getAsInt() : 5,
                    json.has("expires_in") ? json.get("expires_in").getAsInt() : 900
            );
        });
    }

    /**
     * Step 2: Poll Microsoft token endpoint and complete XBL -> XSTS -> Minecraft Services exchange.
     */
    public CompletableFuture<MinecraftSession> completeDeviceCodeFlow(
            String clientId,
            DeviceCodePrompt prompt,
            Consumer<String> statusCallback
    ) {
        return CompletableFuture.supplyAsync(() -> {
            long deadline = System.currentTimeMillis() + (prompt.expiresInSeconds() * 1000L);
            long intervalMs = Math.max(3, prompt.intervalSeconds()) * 1000L;
            String msAccessToken = null;

            while (System.currentTimeMillis() < deadline) {
                try {
                    Thread.sleep(intervalMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Microsoft sign-in cancelled.");
                }

                String body = encodeForm(Map.of(
                        "grant_type", "urn:ietf:params:oauth:grant-type:device_code",
                        "client_id", clientId,
                        "device_code", prompt.deviceCode()
                ));
                JsonObject res = postForm(TOKEN_URL, body);
                if (res.has("access_token")) {
                    msAccessToken = res.get("access_token").getAsString();
                    break;
                }
                String err = res.has("error") ? res.get("error").getAsString() : "";
                if ("authorization_pending".equals(err)) {
                    continue;
                }
                if ("slow_down".equals(err)) {
                    intervalMs += 2000L;
                    continue;
                }
                String desc = res.has("error_description") ? res.get("error_description").getAsString() : err;
                throw new IllegalStateException("Microsoft OAuth failed: " + desc);
            }

            if (msAccessToken == null) {
                throw new IllegalStateException("Device code expired before sign-in completed.");
            }

            statusCallback.accept("Authenticating with Xbox Live...");
            JsonObject xblPayload = new JsonObject();
            JsonObject xblProps = new JsonObject();
            xblProps.addProperty("AuthMethod", "RPS");
            xblProps.addProperty("SiteName", "user.auth.xboxlive.com");
            xblProps.addProperty("RpsTicket", "d=" + msAccessToken);
            xblPayload.add("Properties", xblProps);
            xblPayload.addProperty("RelyingParty", "http://auth.xboxlive.com");
            xblPayload.addProperty("TokenType", "JWT");

            JsonObject xblRes = postJson(XBL_URL, xblPayload, null);
            String xblToken = xblRes.get("Token").getAsString();
            String uhs = xblRes.getAsJsonObject("DisplayClaims")
                    .getAsJsonArray("xui").get(0).getAsJsonObject()
                    .get("uhs").getAsString();

            statusCallback.accept("Authorizing with XSTS...");
            JsonObject xstsPayload = new JsonObject();
            JsonObject xstsProps = new JsonObject();
            xstsProps.addProperty("SandboxId", "RETAIL");
            JsonArray userTokens = new JsonArray();
            userTokens.add(xblToken);
            xstsProps.add("UserTokens", userTokens);
            xstsPayload.add("Properties", xstsProps);
            xstsPayload.addProperty("RelyingParty", "rp://api.minecraftservices.com/");
            xstsPayload.addProperty("TokenType", "JWT");

            JsonObject xstsRes = postJson(XSTS_URL, xstsPayload, null);
            if (!xstsRes.has("Token")) {
                throw new IllegalStateException("XSTS authorization rejected this Microsoft account.");
            }
            String xstsToken = xstsRes.get("Token").getAsString();

            statusCallback.accept("Connecting to Minecraft Services...");
            JsonObject mcPayload = new JsonObject();
            mcPayload.addProperty("identityToken", "XBL3.0 x=" + uhs + ";" + xstsToken);
            JsonObject mcRes = postJson(MC_LOGIN_URL, mcPayload, null);
            if (!mcRes.has("access_token")) {
                throw new IllegalStateException("Minecraft Services declined login.");
            }
            String mcToken = mcRes.get("access_token").getAsString();

            statusCallback.accept("Loading Minecraft profile...");
            JsonObject profile = getJson(MC_PROFILE_URL, mcToken);
            if (!profile.has("name") || !profile.has("id")) {
                throw new IllegalStateException("This Microsoft account does not own Minecraft: Java Edition.");
            }

            MinecraftSession session = new MinecraftSession(
                    profile.get("name").getAsString(),
                    profile.get("id").getAsString(),
                    mcToken
            );
            this.activeSession = session;
            return session;
        });
    }

    private JsonObject postForm(String url, String formBody) {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .header("Accept", "application/json")
                    .timeout(Duration.ofSeconds(20))
                    .POST(HttpRequest.BodyPublishers.ofString(formBody))
                    .build();
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            return gson.fromJson(resp.body(), JsonObject.class);
        } catch (Exception e) {
            throw new IllegalStateException("Network error contacting Microsoft: " + e.getMessage(), e);
        }
    }

    private JsonObject postJson(String url, JsonObject payload, String bearerToken) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .timeout(Duration.ofSeconds(20))
                    .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(payload)));
            if (bearerToken != null && !bearerToken.isBlank()) {
                builder.header("Authorization", "Bearer " + bearerToken);
            }
            HttpResponse<String> resp = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            return gson.fromJson(resp.body(), JsonObject.class);
        } catch (Exception e) {
            throw new IllegalStateException("Network error: " + e.getMessage(), e);
        }
    }

    private JsonObject getJson(String url, String bearerToken) {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                    .header("Authorization", "Bearer " + bearerToken)
                    .header("Accept", "application/json")
                    .timeout(Duration.ofSeconds(20))
                    .GET()
                    .build();
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            return gson.fromJson(resp.body(), JsonObject.class);
        } catch (Exception e) {
            throw new IllegalStateException("Network error loading profile: " + e.getMessage(), e);
        }
    }

    private static String encodeForm(Map<String, String> params) {
        return params.entrySet().stream()
                .map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8)
                        + "=" + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
    }
}

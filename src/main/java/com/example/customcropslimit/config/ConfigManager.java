package com.example.customcropslimit.config;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import java.io.File;

/**
 * 설정 파일 관리자
 * config.yml 파일에서 설정값을 로드 및 관리합니다.
 */
public class ConfigManager {

    private final JavaPlugin plugin;
    private FileConfiguration config;
    private boolean enabled;
    private int maxPotsPerChunk;
    private String limitExceededMessage;
    private boolean debugMode;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * 설정 파일 로드
     */
    public void loadConfig() {
        // 설정 파일이 없으면 기본값으로 생성
        if (!new File(plugin.getDataFolder(), "config.yml").exists()) {
            plugin.saveDefaultConfig();
        }

        // 설정 파일 로드
        this.config = plugin.getConfig();

        // 설정값 읽기
        this.enabled = config.getBoolean("pot-limit.enabled", true);
        this.maxPotsPerChunk = config.getInt("pot-limit.max-pots-per-chunk", 10);
        this.limitExceededMessage = config.getString(
                "pot-limit.limit-exceeded-message",
                "&c청크에 pot의 최대 개수에 도달했습니다!"
        );
        this.debugMode = config.getBoolean("debug", false);

        // 설정값 유효성 검사
        if (maxPotsPerChunk <= 0) {
            plugin.getLogger().warning("max-pots-per-chunk 값이 0 이하입니다. 무제한으로 설정됩니다.");
            this.maxPotsPerChunk = -1;
        }

        // 설정값 로그 출력
        plugin.getLogger().info("설정 파일이 로드되었습니다.");
        plugin.getLogger().info("  - 기능 활성화: " + enabled);
        plugin.getLogger().info("  - 청크당 최대 pot 개수: " + (maxPotsPerChunk < 0 ? "무제한" : maxPotsPerChunk));
        plugin.getLogger().info("  - 디버그 모드: " + debugMode);
    }

    /**
     * 설정 파일 다시 로드
     */
    public void reloadConfig() {
        plugin.reloadConfig();
        loadConfig();
    }

    // Getter 메소드들

    public boolean isEnabled() {
        return enabled;
    }

    public int getMaxPotsPerChunk() {
        return maxPotsPerChunk;
    }

    public String getLimitExceededMessage() {
        return limitExceededMessage;
    }

    public boolean isDebugMode() {
        return debugMode;
    }

    public FileConfiguration getConfig() {
        return config;
    }

    /**
     * 제한 메시지를 포맷팅하여 반환합니다.
     * {max-pots} 변수를 현재 제한값으로 치환합니다.
     *
     * @return 포맷팅된 메시지
     */
    public String getFormattedLimitMessage() {
        return limitExceededMessage.replace("{max-pots}", String.valueOf(maxPotsPerChunk));
    }

    /**
     * 청크당 최대 pot 개수를 설정합니다.
     *
     * @param maxPots 최대 개수 (음수 = 무제한)
     */
    public void setMaxPotsPerChunk(int maxPots) {
        this.maxPotsPerChunk = maxPots;
        config.set("pot-limit.max-pots-per-chunk", maxPots);
        saveConfig();
    }

    /**
     * 기능의 활성화 여부를 설정합니다.
     *
     * @param enabled 활성화 여부
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        config.set("pot-limit.enabled", enabled);
        saveConfig();
    }

    /**
     * 설정 파일을 저장합니다.
     */
    private void saveConfig() {
        try {
            config.save(new File(plugin.getDataFolder(), "config.yml"));
        } catch (Exception e) {
            plugin.getLogger().severe("설정 파일 저장 실패: " + e.getMessage());
        }
    }

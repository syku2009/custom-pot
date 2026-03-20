package com.example.customcropslimit;

import org.bukkit.plugin.java.JavaPlugin;
import com.example.customcropslimit.config.ConfigManager;
import com.example.customcropslimit.listener.PotPlaceListener;
import com.example.customcropslimit.command.PotLimitCommand;

public class CustomCropsLimitPlugin extends JavaPlugin {

    private ConfigManager configManager;

    @Override
    public void onEnable() {
        // 로그 출력
        getLogger().info("==================================");
        getLogger().info("CustomCropsLimit Plugin 활성화됨!");
        getLogger().info("==================================");

        // 설정 로드
        this.configManager = new ConfigManager(this);
        configManager.loadConfig();

        // 리스너 등록
        if (configManager.isEnabled()) {
            getServer().getPluginManager().registerEvents(
                    new PotPlaceListener(this, configManager),
                    this
            );
            getLogger().info("Pot 청크당 개수 제한 기능이 활성화되었습니다.");
            getLogger().info("청크당 최대 pot 개수: " + configManager.getMaxPotsPerChunk());
        } else {
            getLogger().warning("Pot 청크당 개수 제한 기능이 비활성화되어 있습니다.");
        }

        // 명령어 등록
        PotLimitCommand potLimitCommand = new PotLimitCommand(this, configManager);
        getCommand("potlimit").setExecutor(potLimitCommand);
        getCommand("potlimit").setTabCompleter(potLimitCommand);
        getLogger().info("명령어가 등록되었습니다. /potlimit");
    }

    @Override
    public void onDisable() {
        getLogger().info("CustomCropsLimit Plugin 비활성화됨!");
    }

    /**
     * ConfigManager 인스턴스 반환
     */
    public ConfigManager getConfigManager() {
        return configManager;
    }

    /**
     * 디버그 로그 출력
     */
    public void debug(String message) {
        if (configManager.isDebugMode()) {
            getLogger().info("[DEBUG] " + message);
        }
    }
}

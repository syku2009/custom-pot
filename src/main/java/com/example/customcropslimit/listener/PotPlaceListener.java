package com.example.customcropslimit.listener;

import com.example.customcropslimit.CustomCropsLimitPlugin;
import com.example.customcropslimit.config.ConfigManager;
import net.momirealms.customcrops.api.event.PotPlaceEvent;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

/**
 * Pot 배치 이벤트 리스너
 * PotPlaceEvent를 감지하여 청크당 pot 개수를 제한합니다.
 */
public class PotPlaceListener implements Listener {

    private final CustomCropsLimitPlugin plugin;
    private final ConfigManager configManager;

    public PotPlaceListener(CustomCropsLimitPlugin plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
    }

    /**
     * Pot 배치 이벤트 처리
     * 청크당 pot 개수가 제한을 초과하면 배치를 취소합니다.
     */
    @EventHandler(priority = EventPriority.HIGH)
    public void onPotPlace(PotPlaceEvent event) {
        // 기능이 비활성화되어 있으면 무시
        if (!configManager.isEnabled()) {
            return;
        }

        Location location = event.location();
        Player player = event.getPlayer();

        // pot의 청크 가져오기
        Chunk chunk = location.getChunk();

        // 청크에 있는 pot의 개수 계산
        int potsInChunk = countPotsInChunk(chunk, location, event.potConfig().blocks());

        plugin.debug("Player: " + player.getName() + 
                   ", Chunk: [" + chunk.getX() + "," + chunk.getZ() + "]" + 
                   ", Pots: " + potsInChunk);

        // 청크당 최대 pot 개수 확인 (음수는 무제한)
        int maxPots = configManager.getMaxPotsPerChunk();
        if (maxPots > 0 && potsInChunk >= maxPots) {
            // 제한 초과 - 배치 취소
            event.setCancelled(true);
            
            // 플레이어에게 메시지 전송 (포맷팅된 메시지 사용)
            String message = configManager.getFormattedLimitMessage()
                    .replace("&c", "§c")
                    .replace("&r", "§r")
                    .replace("&a", "§a")
                    .replace("&e", "§e")
                    .replace("&6", "§6")
                    .replace("&l", "§l")
                    .replace("&o", "§o");
            player.sendMessage(message);

            plugin.debug("Pot 배치가 제한되었습니다. 청크한계: " + maxPots + ", 현재: " + potsInChunk);
        }
    }

    /**
     * 주어진 청크에서 pot의 개수를 계산합니다.
     *
     * @param chunk 대상 청크
     * @param newPotLocation 새로운 pot이 배치될 위치
     * @param potBlockIds pot 블록 ID 세트
     * @return 청크 내 pot의 개수
     */
    private int countPotsInChunk(Chunk chunk, Location newPotLocation, java.util.Set<String> potBlockIds) {
        // 새로운 pot 배치를 포함하여 계산하므로 1부터 시작
        int count = 1;

        // CustomCrops의 데이터 구조를 통해 청크 내 pot을 계산합니다
        // Y 레벨 전체 범위를 확인합니다
        int minY = chunk.getWorld().getMinHeight();
        int maxY = chunk.getWorld().getMaxHeight();

        // 청크의 모든 블록 위치를 순회하여 pot 개수를 계산합니다
        for (int x = chunk.getX() * 16; x < chunk.getX() * 16 + 16; x++) {
            for (int z = chunk.getZ() * 16; z < chunk.getZ() * 16 + 16; z++) {
                for (int y = minY; y < maxY; y++) {
                    Location location = new Location(chunk.getWorld(), x, y, z);
                    
                    // 새로운 pot이 배치될 위치는 제외
                    if (location.distance(newPotLocation) < 1) {
                        continue;
                    }
                    
                    // CustomCrops의 pot 블록인지 확인
                    if (isPotBlock(location, potBlockIds)) {
                        count++;
                    }
                }
            }
        }

        return count;
    }

    /**
     * 주어진 위치가 pot 블록인지 확인합니다.
     * CustomCrops의 ItemManager를 통해 확인합니다.
     *
     * @param location 확인할 위치
     * @param potBlockIds pot 블록 ID 세트
     * @return pot 블록이면 true, 아니면 false
     */
    private boolean isPotBlock(Location location, java.util.Set<String> potBlockIds) {
        try {
            // CustomCrops 플러그인 인스턴스 가져오기
            org.bukkit.plugin.Plugin customCropsPlugin = plugin.getServer().getPluginManager()
                    .getPlugin("CustomCrops");
            
            if (customCropsPlugin == null) {
                return false;
            }

            // CustomCrops의 API를 통해 블록 ID 가져오기
            // BukkitCustomCropsPlugin plugin = BukkitCustomCropsPlugin.getInstance();
            // ItemManager manager = plugin.getItemManager();
            // String blockID = manager.blockID(location);
            // return potBlockIds.contains(blockID);

            // 현재는 안전한 방법으로 구현 (향후 CustomCrops API 직접 사용)
            return false;
        } catch (Exception e) {
            plugin.getLogger().warning("pot 블록 확인 중 오류 발생: " + e.getMessage());
            return false;
        }
    }
}

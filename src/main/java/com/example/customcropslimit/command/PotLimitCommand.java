package com.example.customcropslimit.command;

import com.example.customcropslimit.CustomCropsLimitPlugin;
import com.example.customcropslimit.config.ConfigManager;
import net.kyori.adventure.text.Component;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Pot 개수 제한 관련 명령어 핸들러
 * /potlimit 명령어를 처리합니다.
 */
public class PotLimitCommand implements CommandExecutor, TabCompleter {

    private final CustomCropsLimitPlugin plugin;
    private final ConfigManager configManager;

    public PotLimitCommand(CustomCropsLimitPlugin plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // 권한 확인
        if (!sender.hasPermission("customcropslimit.command")) {
            sender.sendMessage("§c이 명령어를 실행할 권한이 없습니다.");
            return true;
        }

        // 인자가 없으면 도움말 표시
        if (args.length == 0) {
            showHelp(sender);
            return true;
        }

        String subcommand = args[0].toLowerCase();

        switch (subcommand) {
            case "set":
                return handleSet(sender, args);
            case "get":
                return handleGet(sender, args);
            case "enable":
                return handleEnable(sender, args);
            case "disable":
                return handleDisable(sender, args);
            case "reload":
                return handleReload(sender, args);
            case "status":
                return handleStatus(sender, args);
            default:
                sender.sendMessage("§c알 수 없는 하위 명령어입니다. /potlimit로 도움말을 확인하세요.");
                return true;
        }
    }

    /**
     * /potlimit set <개수> - 청크당 최대 pot 개수 설정
     */
    private boolean handleSet(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("§c사용법: /potlimit set <개수>");
            sender.sendMessage("§c예: /potlimit set 10");
            return true;
        }

        try {
            int maxPots = Integer.parseInt(args[1]);

            if (maxPots == 0) {
                sender.sendMessage("§c개수는 0이 아닌 값으로 설정해야 합니다. (음수 = 무제한)");
                return true;
            }

            configManager.setMaxPotsPerChunk(maxPots);
            
            if (maxPots < 0) {
                sender.sendMessage("§a청크당 최대 pot 개수가 §e무제한§a으로 설정되었습니다.");
            } else {
                sender.sendMessage("§a청크당 최대 pot 개수가 §e" + maxPots + "§a개로 설정되었습니다.");
            }

            plugin.getLogger().info(sender.getName() + "이(가) 청크당 최대 pot 개수를 " + 
                    (maxPots < 0 ? "무제한" : maxPots) + "으로 설정했습니다.");
            return true;
        } catch (NumberFormatException e) {
            sender.sendMessage("§c숫자를 올바르게 입력해주세요.");
            return true;
        }
    }

    /**
     * /potlimit get - 현재 설정값 조회
     */
    private boolean handleGet(CommandSender sender, String[] args) {
        int maxPots = configManager.getMaxPotsPerChunk();
        String limitMessage = configManager.getFormattedLimitMessage();

        sender.sendMessage("§6=== Pot 제한 설정 ===");
        sender.sendMessage("§e청크당 최대 pot 개수: §a" + (maxPots < 0 ? "무제한" : maxPots));
        sender.sendMessage("§e메시지: §a" + limitMessage.replace("§", "&"));
        return true;
    }

    /**
     * /potlimit enable - 기능 활성화
     */
    private boolean handleEnable(CommandSender sender, String[] args) {
        if (configManager.isEnabled()) {
            sender.sendMessage("§eot 제한 기능이 이미 활성화되어 있습니다.");
            return true;
        }

        configManager.setEnabled(true);
        sender.sendMessage("§aPot 제한 기능이 활성화되었습니다.");
        plugin.getLogger().info(sender.getName() + "이(가) Pot 제한 기능을 활성화했습니다.");
        return true;
    }

    /**
     * /potlimit disable - 기능 비활성화
     */
    private boolean handleDisable(CommandSender sender, String[] args) {
        if (!configManager.isEnabled()) {
            sender.sendMessage("§ePot 제한 기능이 이미 비활성화되어 있습니다.");
            return true;
        }

        configManager.setEnabled(false);
        sender.sendMessage("§aPot 제한 기능이 비활성화되었습니다.");
        plugin.getLogger().info(sender.getName() + "이(가) Pot 제한 기능을 비활성화했습니다.");
        return true;
    }

    /**
     * /potlimit reload - 설정 다시 로드
     */
    private boolean handleReload(CommandSender sender, String[] args) {
        configManager.reloadConfig();
        sender.sendMessage("§a설정이 다시 로드되었습니다.");
        
        int maxPots = configManager.getMaxPotsPerChunk();
        sender.sendMessage("§e현재 청크당 최대 pot 개수: §a" + (maxPots < 0 ? "무제한" : maxPots));
        
        plugin.getLogger().info(sender.getName() + "이(가) 설정을 다시 로드했습니다.");
        return true;
    }

    /**
     * /potlimit status - 현재 상태 표시
     */
    private boolean handleStatus(CommandSender sender, String[] args) {
        boolean enabled = configManager.isEnabled();
        int maxPots = configManager.getMaxPotsPerChunk();
        boolean debugMode = configManager.isDebugMode();

        sender.sendMessage("§6=== CustomCropsLimit 상태 ===");
        sender.sendMessage("§e기능 활성화: §a" + (enabled ? "활성화" : "비활성화"));
        sender.sendMessage("§e청크당 최대 pot 개수: §a" + (maxPots < 0 ? "무제한" : maxPots));
        sender.sendMessage("§e디버그 모드: §a" + (debugMode ? "활성화" : "비활성화"));
        return true;
    }

    /**
     * 도움말 표시
     */
    private void showHelp(CommandSender sender) {
        sender.sendMessage("§6=== CustomCropsLimit 명령어 ===");
        sender.sendMessage("§e/potlimit set <개수> §a- 청크당 최대 pot 개수 설정 (음수=무제한)");
        sender.sendMessage("§e/potlimit get §a- 현재 설정값 조회");
        sender.sendMessage("§e/potlimit enable §a- 제한 기능 활성화");
        sender.sendMessage("§e/potlimit disable §a- 제한 기능 비활성화");
        sender.sendMessage("§e/potlimit reload §a- 설정 다시 로드 (config.yml)");
        sender.sendMessage("§e/potlimit status §a- 현재 상태 표시");
        sender.sendMessage("§c권한: customcropslimit.command");
    }

    /**
     * 탭 완성
     */
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("customcropslimit.command")) {
            return new ArrayList<>();
        }

        if (args.length == 1) {
            List<String> completions = new ArrayList<>(Arrays.asList(
                    "set", "get", "enable", "disable", "reload", "status"
            ));
            return completions;
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("set")) {
            List<String> completions = new ArrayList<>();
            completions.add(String.valueOf(configManager.getMaxPotsPerChunk()));
            completions.add("10");
            completions.add("20");
            completions.add("50");
            completions.add("-1");
            return completions;
        }

        return new ArrayList<>();
    }
}

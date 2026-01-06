package chl.vg.potatoborder;

import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

public final class PotatoBorder extends JavaPlugin {
    private PluginConfig config;
    private boolean scheduled = false;

    private class BorderExtender implements Runnable {
        @Override
        public void run() {
            scheduled = false;
            if (!config.isSchedulingEnabled()) return;
            if (getNowTimestamp() >= config.getNextExtension()) {
                config.extendBorder();
                updateBorder();
                config.setNextExtension(getNowTimestamp() + config.getDelay());
                scheduled = true;
                getServer().getScheduler().runTaskLater(PotatoBorder.this, getExtender(), config.getDelay());
            } else {
                scheduled = true;
                getServer().getScheduler().runTaskLater(PotatoBorder.this, getExtender(), getTaskDelay());
            }
        }
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        config = new PluginConfig(this);
        getConfig().options().copyDefaults(true);
        CommandHandler commandHandler = new CommandHandler(this);
        commandHandler.registerCommands();
        final long taskDelay = getTaskDelay();
        getServer().getScheduler().runTaskLater(this, getExtender(), Math.max(0L, taskDelay));
    }

    long getNowTimestamp() {
        return LocalDateTime.now().toEpochSecond(ZoneOffset.ofHours(config.getTzOffset()));
    }

    /* package-private */ long getTaskDelay() {
        return config.getNextExtension() - getNowTimestamp();
    }

    public Runnable getExtender() {
        return new BorderExtender();
    }

    public void schedule(){
        if(scheduled) return;
        scheduled = true;
        getServer().getScheduler().runTaskLater(this, getExtender(), config.getNextExtension() - getNowTimestamp());
    }

    /* package-private */ void updateBorder() {
        for (World world : getServer().getWorlds()) {
            world.getWorldBorder().setCenter(config.getBorderCenter().toLocation(world));
            world.getWorldBorder().changeSize(config.getBorderRadius(), config.getExtendingDuration());
        }
    }

    @Override
    public void onDisable() {
        config.save();
    }

    public PluginConfig getPluginConfig() {
        return config;
    }
}

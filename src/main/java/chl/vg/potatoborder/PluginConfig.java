package chl.vg.potatoborder;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.util.Vector;

import java.io.IOException;

// we also store some runtime data here, not just config, but idgaf
public class PluginConfig {
    private final PotatoBorder plugin;
    private final FileConfiguration config;

    private boolean schedulingEnabled;
    private Vector borderCenter;
    // :NOTE: is it really radius or diameter?
    private int borderSize;
    private long nextExtension;
    private long delay;
    private int borderDiff; // ..erence? idk
    private int tzOffset;
    private int extendingDuration;

    public PluginConfig(final PotatoBorder plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
        load();
    }

    private void load() {
        schedulingEnabled = config.getBoolean("schedulingEnabled");
        borderCenter = config.getVector("borderCenter");
        borderSize = config.getInt("borderSize");
        if(schedulingEnabled) {
            nextExtension = config.getLong("nextExtension");
            delay = config.getLong("delay");
            borderDiff = config.getInt("borderDiff");
        }
        tzOffset = config.getInt("tzOffset", 0);
        extendingDuration = config.getInt("extendingDuration", 0);
    }

    public void save() {
        plugin.saveConfig();
        plugin.getLogger().warning("Saving config.");
    }

    public boolean isSchedulingEnabled() {
        return schedulingEnabled;
    }

    public Vector getBorderCenter() {
        return borderCenter;
    }

    public int getborderSize() {
        return borderSize;
    }

    public long getNextExtension() {
        return nextExtension;
    }

    public long getDelay() {
        return delay;
    }

    public int getBorderDiff() {
        return borderDiff;
    }

    public int getTzOffset() {
        return tzOffset;
    }

    public int getExtendingDuration() {
        return extendingDuration;
    }

    public void setborderSize(int borderSize) {
        this.borderSize = borderSize;
        config.set("borderSize", borderSize);
//        save();
    }

    public void extendBorder(){
        setborderSize(borderSize + borderDiff);
//        save();
    }

    public void setNextExtension(long nextExtension) {
        this.nextExtension = nextExtension;
        config.set("nextExtension", nextExtension);
//        save();
    }

    public void setBorderCenter(Vector borderCenter) {
        this.borderCenter = borderCenter;
        config.set("borderCenter", borderCenter);
//        save();
    }

    public void setSchedulingEnabled(boolean schedulingEnabled) {
        this.schedulingEnabled = schedulingEnabled;
        config.set("schedulingEnabled", schedulingEnabled);
//        save();
    }

    public void setDelay(long delay) {
        this.delay = delay;
        config.set("delay", delay);
//        save();
    }

    public void setBorderDiff(int borderDiff) {
        this.borderDiff = borderDiff;
        config.set("borderDiff", borderDiff);
//        save();
    }
}

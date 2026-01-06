package chl.vg.potatoborder;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.BlockPositionResolver;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.function.Predicate;

public class CommandHandler {
    private final PotatoBorder plugin;

    public CommandHandler(PotatoBorder plugin) {
        this.plugin = plugin;
    }

    public void registerCommands() {
        registerAlias("potatoborder");
        registerAlias("pb");
    }

    public void registerAlias(String name) {
        var manager = plugin.getLifecycleManager();
        final Predicate<CommandSourceStack> permsPred = (CommandSourceStack source) -> source.getSender().hasPermission("potatoborder.command");
        manager.registerEventHandler(LifecycleEvents.COMMANDS, event -> {

            var rootBuilder = Commands.literal(name)
                    .then(Commands.literal("status").executes(ctx -> {
                        // :NOTE: isn't NBT deprecated or smth like that??
                        ctx.getSource().getSender().sendMessage(getStatus());
                        return Command.SINGLE_SUCCESS;
                    }))
                    .then(Commands.literal("dump").executes(ctx -> {
                        ctx.getSource().getSender().sendMessage(getConfigDump());
                        return Command.SINGLE_SUCCESS;
                    }))
                    .then(Commands.literal("setCenter")
                            .requires(permsPred).then(Commands.argument("center", ArgumentTypes.blockPosition()).executes(ctx -> {
                                var position = ctx.getArgument("center", BlockPositionResolver.class).resolve(ctx.getSource());
                                plugin.getPluginConfig().setBorderCenter(position.toVector());
                                ctx.getSource().getSender().sendMessage(Component.text("Success!"));
                                return Command.SINGLE_SUCCESS;
                            }))
                    ).then(Commands.literal("setSize")
                            .requires(permsPred).then(Commands.argument("size", IntegerArgumentType.integer(0)).executes(ctx -> {
                                int size = IntegerArgumentType.getInteger(ctx, "size");
                                plugin.getPluginConfig().setBorderRadius(size);
                                ctx.getSource().getSender().sendMessage(Component.text("Success!"));
                                return Command.SINGLE_SUCCESS;
                            }))
                    ).then(Commands.literal("setBorder")
                            .requires(permsPred).then(Commands.argument("center", ArgumentTypes.blockPosition())
                                    .then(Commands.argument("size", IntegerArgumentType.integer(0)).executes(ctx -> {
                                        int size = IntegerArgumentType.getInteger(ctx, "size");
                                        var position = ctx.getArgument("center", BlockPositionResolver.class).resolve(ctx.getSource());
                                        plugin.getPluginConfig().setBorderCenter(position.toVector());
                                        plugin.getPluginConfig().setBorderRadius(size);
                                        ctx.getSource().getSender().sendMessage(Component.text("Success!"));
                                        return Command.SINGLE_SUCCESS;
                                    })))
                    ).then(Commands.literal("updateBorder")
                            .requires(permsPred).executes(ctx -> {
                                plugin.updateBorder();
                                ctx.getSource().getSender().sendMessage(Component.text("Success!"));
                                return Command.SINGLE_SUCCESS;
                            })
                    ).then(Commands.literal("enable").requires(permsPred)
                            .then(Commands.argument("enabled", BoolArgumentType.bool()).executes(ctx -> {
                                boolean enabled = BoolArgumentType.getBool(ctx, "enabled");
                                plugin.getPluginConfig().setSchedulingEnabled(enabled);
                                plugin.schedule();
                                ctx.getSource().getSender().sendMessage(Component.text("Success!"));
                                return Command.SINGLE_SUCCESS;
                            }))
                    ).then(Commands.literal("setDelay").requires(permsPred)
                            .then(Commands.argument("delay", IntegerArgumentType.integer(1)).executes(ctx -> {
                                int delay = IntegerArgumentType.getInteger(ctx, "delay");
                                plugin.getPluginConfig().setDelay(delay);
                                ctx.getSource().getSender().sendMessage(Component.text("Success!"));
                                return Command.SINGLE_SUCCESS;
                            }))
                    ).then(Commands.literal("setDiff").requires(permsPred)
                            .then(Commands.argument("diff", IntegerArgumentType.integer()).executes(ctx -> {
                                int diff = IntegerArgumentType.getInteger(ctx, "diff");
                                plugin.getPluginConfig().setBorderDiff(diff);
                                ctx.getSource().getSender().sendMessage(Component.text("Success!"));
                                return Command.SINGLE_SUCCESS;
                            }))
                    ).then(Commands.literal("setExtension").requires(permsPred).then(Commands.argument("diff", IntegerArgumentType.integer())
                            .then(Commands.argument("delay", IntegerArgumentType.integer(1)).executes(ctx -> {
                                int diff = IntegerArgumentType.getInteger(ctx, "diff");
                                int delay = IntegerArgumentType.getInteger(ctx, "delay");
                                plugin.getPluginConfig().setDelay(delay);
                                plugin.getPluginConfig().setBorderDiff(diff);
                                ctx.getSource().getSender().sendMessage(Component.text("Success!"));
                                return Command.SINGLE_SUCCESS;
                            })))
                    ).then(Commands.literal("setNext").requires(permsPred)
                            .then(Commands.argument("nextExtension", IntegerArgumentType.integer()).executes(ctx -> {
                                int nextExtension = IntegerArgumentType.getInteger(ctx, "nextExtension");
                                plugin.getPluginConfig().setNextExtension(nextExtension);
                                ctx.getSource().getSender().sendMessage(Component.text("Success!"));
                                return Command.SINGLE_SUCCESS;
                            }))
                    ).build();
            event.registrar().register(rootBuilder);
        });

    }

    private @NotNull Component getConfigDump() {
        PluginConfig config = plugin.getPluginConfig();
        String sb = "schedulingEnabled: " + config.isSchedulingEnabled() + '\n' +
                "borderCenter: " + config.getBorderCenter() + '\n' +
                "borderRadius: " + config.getBorderRadius() + '\n' +
                "nextExtension: " + config.getNextExtension() + '\n' +
                "delay: " + config.getDelay() + '\n' +
                "borderDiff: " + config.getBorderDiff() + '\n' +
                "tzOffset: " + config.getTzOffset() + '\n' +
                "extendingDuration: " + config.getExtendingDuration() + '\n';
        return Component.text(sb);
    }

    public Component getStatus() {
        // TODO: better info
        return Component.text("Until next extension: " + plugin.getTaskDelay() + " seconds.");
    }
}

package com.quang.tft;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.commands.arguments.EntityArgument;

@Mod.EventBusSubscriber(modid = TftMod.MODID)
public class TftEvents {
    @SubscribeEvent
    public static void onKill(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player) {
            Quests.onKill(player, event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player) {
            Quests.onMine(player, event.getState());
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player
                && player.tickCount % 40 == 0) {
            Quests.tick(player);
        }
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        // /tftcoin <số>: cộng hoặc trừ coin cho bản thân (cần quyền OP)
        event.getDispatcher().register(Commands.literal("tftcoin")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("amount", IntegerArgumentType.integer(-100000, 100000))
                        .executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            TftData.addCoins(p, IntegerArgumentType.getInteger(ctx, "amount"));
                            ctx.getSource().sendSuccess(
                                    () -> Component.literal("Coin hiện có: " + TftData.getCoins(p)), false);
                            return 1;
                        })));

        // /tftlevel <1-10>: đặt cấp NPC và làm mới bảng quest (cần quyền OP)
        event.getDispatcher().register(Commands.literal("tftlevel")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("level", IntegerArgumentType.integer(1, Quests.MAX_LEVEL))
                        .executes(ctx -> {
                            QuestBoardData board = QuestBoardData.get(ctx.getSource().getServer());
                            board.level = IntegerArgumentType.getInteger(ctx, "level");
                            board.regenerate();
                            ctx.getSource().sendSuccess(
                                    () -> Component.literal("NPC cấp " + board.level), false);
                            return 1;
                        })));

        // /tftpay <người nhận> <số coin>: chuyển coin cho người chơi khác
        event.getDispatcher().register(Commands.literal("tftpay")
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                .executes(ctx -> {
                                    ServerPlayer from = ctx.getSource().getPlayerOrException();
                                    ServerPlayer to = EntityArgument.getPlayer(ctx, "player");
                                    int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                    if (from == to) {
                                        ctx.getSource().sendFailure(
                                                Component.literal("Bạn không thể chuyển coin cho chính mình."));
                                        return 0;
                                    }
                                    if ((long) TftData.getCoins(to) + amount > 2_000_000_000L) {
                                        ctx.getSource().sendFailure(
                                                Component.literal("Người nhận không thể giữ thêm nhiều coin như vậy."));
                                        return 0;
                                    }
                                    if (!TftData.spend(from, amount)) {
                                        ctx.getSource().sendFailure(Component.literal(
                                                "Bạn không đủ coin. Hiện có " + TftData.getCoins(from) + "."));
                                        return 0;
                                    }
                                    TftData.addCoins(to, amount);
                                    ctx.getSource().sendSuccess(() -> Component.literal(
                                            "Đã chuyển " + amount + " coin cho " + to.getName().getString() + "."), false);
                                    to.sendSystemMessage(Component.literal(
                                            from.getName().getString() + " đã chuyển cho bạn " + amount + " coin."));
                                    return 1;
                                }))));

        // /tftbalance: xem số coin của mình
        event.getDispatcher().register(Commands.literal("tftbalance")
                .executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    ctx.getSource().sendSuccess(
                            () -> Component.literal("Coin hiện có: " + TftData.getCoins(p)), false);
                    return 1;
                }));

        // /tftquest: xem tiến độ quest của mình
        event.getDispatcher().register(Commands.literal("tftquest")
                .executes(ctx -> {
                    Quests.showProgress(ctx.getSource().getPlayerOrException());
                    return 1;
                }));
    }
}

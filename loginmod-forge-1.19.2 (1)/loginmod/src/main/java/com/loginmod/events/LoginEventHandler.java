package com.loginmod.events;

import com.loginmod.data.PlayerDataManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class LoginEventHandler {

    // ======= THÔNG BÁO HỆ THỐNG =======
    private static final String HEADER =
        "§8§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━";

    private static final String MSG_WELCOME_NEW =
        HEADER + "\n" +
        "§6§l  ✦ CHÀO MỪNG ĐẾN VỚI SERVER! ✦\n" +
        "§7  Bạn chưa có tài khoản.\n" +
        "§7  Hãy tạo tài khoản để bắt đầu chơi:\n\n" +
        "§a  /register §f<mật_khẩu> <xác_nhận>\n" +
        "§7  (Mật khẩu tối thiểu 6 ký tự)\n" +
        HEADER;

    private static final String MSG_WELCOME_BACK =
        HEADER + "\n" +
        "§b§l  ✦ CHÀO MỪNG TRỞ LẠI! ✦\n" +
        "§7  Vui lòng đăng nhập để tiếp tục:\n\n" +
        "§a  /login §f<mật_khẩu>\n" +
        HEADER;

    private static final String MSG_BLOCKED =
        "§c§l[!] §cBạn cần đăng nhập trước!\n§7Dùng §a/login <mật_khẩu> §7để tiếp tục.";

    // ======= SỰ KIỆN PLAYER JOIN =======
    @SubscribeEvent
    public void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        PlayerDataManager.removeAuthenticated(player.getUUID());

        // Áp dụng hiệu ứng ngay khi join
        applyLockEffects(player);

        if (PlayerDataManager.isRegistered(player.getGameProfile().getName())) {
            player.sendSystemMessage(Component.literal(MSG_WELCOME_BACK));
        } else {
            player.sendSystemMessage(Component.literal(MSG_WELCOME_NEW));
        }
    }

    // ======= SỰ KIỆN PLAYER RỜI =======
    @SubscribeEvent
    public void onPlayerLeave(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        PlayerDataManager.removeAuthenticated(player.getUUID());
    }

    // ======= SERVER TICK - Liên tục áp hiệu ứng cho đến khi login =======
    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            if (!PlayerDataManager.isAuthenticated(player.getUUID())) {
                applyLockEffects(player);
            }
        }
    }

    /**
     * Áp dụng hiệu ứng khóa player:
     * - Mù hoàn toàn (Blindness)
     * - Đứng yên (Slowness 255)
     * - Không nhảy được (Jump Boost -1 âm / dùng Slowness để lock)
     * Thời gian 40 tick (2 giây) tự renew mỗi tick → không bao giờ hết
     */
    private void applyLockEffects(ServerPlayer player) {
        // Mù hoàn toàn
        player.addEffect(new MobEffectInstance(
            MobEffects.BLINDNESS, 40, 0, false, false, false
        ));

        // Đứng yên hoàn toàn (Slowness level 255)
        player.addEffect(new MobEffectInstance(
            MobEffects.MOVEMENT_SLOWDOWN, 40, 255, false, false, false
        ));

        // Không nhảy được (Jump Boost âm)
        player.addEffect(new MobEffectInstance(
            MobEffects.JUMP, 40, 128, false, false, false
        ));

        // Đặt vận tốc về 0
        player.setDeltaMovement(0, 0, 0);
    }

    /**
     * Gỡ toàn bộ hiệu ứng sau khi login thành công
     */
    public static void removeLockEffects(ServerPlayer player) {
        player.removeEffect(MobEffects.BLINDNESS);
        player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        player.removeEffect(MobEffects.JUMP);
    }

    // ======= CHẶN NHẬN SÁT THƯƠNG =======
    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!PlayerDataManager.isAuthenticated(player.getUUID())) {
            if (!(event.getSource() == DamageSource.OUT_OF_WORLD)) {
                event.setCanceled(true);
            }
        }
    }

    // ======= CHẶN CHAT =======
    @SubscribeEvent
    public void onChat(ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        if (!PlayerDataManager.isAuthenticated(player.getUUID())) {
            event.setCanceled(true);
            player.sendSystemMessage(Component.literal(MSG_BLOCKED));
        }
    }

    // ======= CHẶN TƯƠNG TÁC =======
    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!PlayerDataManager.isAuthenticated(player.getUUID())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!PlayerDataManager.isAuthenticated(player.getUUID())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!PlayerDataManager.isAuthenticated(player.getUUID())) {
            event.setCanceled(true);
        }
    }

    // ======= CHẶN LỆNH (Trừ /login và /register) =======
    @SubscribeEvent
    public void onCommand(CommandEvent event) {
        String input = event.getParseResults().getReader().getString().trim();
        if (input.startsWith("login") || input.startsWith("register")) return;

        if (event.getParseResults().getContext().getSource().getEntity() instanceof ServerPlayer player) {
            if (!PlayerDataManager.isAuthenticated(player.getUUID())) {
                event.setCanceled(true);
                player.sendSystemMessage(Component.literal(MSG_BLOCKED));
            }
        }
    }

    // ======= CHẶN CHẾT KHI CHƯA LOGIN =======
    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!PlayerDataManager.isAuthenticated(player.getUUID())) {
            event.setCanceled(true);
        }
    }
}

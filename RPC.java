package dev.larrox.discord;

import de.jcm.discordgamesdk.Core;
import de.jcm.discordgamesdk.CreateParams;
import de.jcm.discordgamesdk.activity.Activity;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicBoolean;

public class RPC {
    private static final Activity ACTIVITY = new Activity();
    private static final System.Logger LOG = System.getLogger("Discord-RPC");
    private static final AtomicBoolean STARTED = new AtomicBoolean();
    private static volatile boolean running = true;

    // TODO: replace 0L with your Discord application ID (https://discord.com/developers/applications)
    private static final long CLIENT_ID = 0L;
    private static final long UPDATE_INTERVAL_MS = 2000;
    private static final long RETRY_DELAY_MS = 10_000;

    private static String lastDetails = "";
    private static String lastState = "";
    private static String lastPlayerName = "";

    private static boolean isInMainMenu() {
        return Minecraft.getInstance().level == null;
    }

    private static boolean isOnMultiplayerServer() {
        return Minecraft.getInstance().level != null && !Minecraft.getInstance().isSingleplayer();
    }

    public static void stop() {
        running = false;
    }

    public static void start() {
        if (CLIENT_ID == 0L) {
            LOG.log(System.Logger.Level.ERROR, "RPC.CLIENT_ID is not set. Put your Discord application ID in RPC.java.");
            return;
        }
        if (!STARTED.compareAndSet(false, true)) return;
        running = true;

        Thread thread = new Thread(() -> {
            final CreateParams params = new CreateParams();
            params.setClientID(CLIENT_ID);
            params.setFlags(CreateParams.Flags.NO_REQUIRE_DISCORD);

            ACTIVITY.timestamps().setStart(Instant.now());
            ACTIVITY.assets().setLargeText("A Cool Hover Text for my Large Image");
            ACTIVITY.assets().setLargeImage("large");

            while (running) {
                try (final Core core = new Core(params)) {
                    lastDetails = "";
                    lastState = "";
                    lastPlayerName = "";

                    while (running) {
                        String details;
                        if (isInMainMenu()) {
                            details = "In Main Menu";
                        } else if (isOnMultiplayerServer()) {
                            details = "In Multiplayer";
                        } else {
                            details = "In Singleplayer";
                        }

                        String state = "with A cool Client";
                        String playerName = Minecraft.getInstance().getGameProfile() != null ?
                                Minecraft.getInstance().getGameProfile().name() : "Minecraft-Player";

                        boolean needsUpdate = !details.equals(lastDetails) ||
                                !state.equals(lastState) ||
                                !playerName.equals(lastPlayerName);

                        if (needsUpdate) {
                            ACTIVITY.setDetails(details);
                            ACTIVITY.setState(state);

                            if (!playerName.equals(lastPlayerName)) {
                                updatePlayerHead();
                                ACTIVITY.assets().setSmallText(playerName);
                            }

                            core.activityManager().updateActivity(ACTIVITY);

                            lastDetails = details;
                            lastState = state;
                            lastPlayerName = playerName;
                        }

                        if (!sleep(UPDATE_INTERVAL_MS)) return;
                    }
                } catch (Exception e) {
                    LOG.log(System.Logger.Level.WARNING,
                            "Discord connection failed, retrying in " + RETRY_DELAY_MS / 1000 + " s", e);
                    if (!sleep(RETRY_DELAY_MS)) return;
                }
            }
        }, "Discord-RPC");
        thread.setDaemon(true);
        thread.start();
    }

    /** @return false if the thread was interrupted and should stop */
    private static boolean sleep(long millis) {
        try {
            Thread.sleep(millis);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private static void updatePlayerHead() {
        if (Minecraft.getInstance().getGameProfile() == null) return;
        String uuid = Minecraft.getInstance().getGameProfile().id().toString();
        ACTIVITY.assets().setSmallImage(getPlayerHeadURL(uuid, "head", 3));
    }

    @Contract(pure = true)
    private static @NotNull String getPlayerHeadURL(String uuid, String type, int size) {
        return "https://api.mineatar.io/" + type + "/" + uuid + "?scale=" + size;
    }
}

package dev.godmoder.combatvisuals;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team;

public final class HitboxRenderer {
    private HitboxRenderer() {
    }

    /** Order: chosen player color, chosen team color, the team's own color. */
    private static Integer customColor(LivingEntity living) {
        if (living instanceof Player) {
            Integer own = Config.playerColors.get(living.getScoreboardName().toLowerCase(Locale.ROOT));
            if (own != null) {
                return own;
            }
        }
        Team team = living.getTeam();
        if (team == null) {
            return null;
        }
        Integer chosen = Config.teamColors.get(team.getName());
        if (chosen != null) {
            return chosen;
        }
        if (Config.useTeamColors && team instanceof PlayerTeam playerTeam) {
            Integer rgb = playerTeam.getColor().getColor();
            if (rgb != null) {
                return 0xFF000000 | rgb;
            }
        }
        return null;
    }

    public static void emit() {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer self = client.player;
        if (!Config.hitboxes || self == null || client.level == null || CombatVisuals.inReplay()) {
            return;
        }

        float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 eye = self.getEyePosition(partial);
        double reach = self.entityInteractionRange();
        double maxSq = Config.maxDistance * Config.maxDistance;

        for (Entity entity : client.level.entitiesForRendering()) {
            if (entity == self || !(entity instanceof LivingEntity living) || entity instanceof ArmorStand) {
                continue;
            }
            if (!living.isAlive() || living.isInvisible() || living.isSpectator()) {
                continue;
            }
            if (Config.playersOnly && !(living instanceof Player)) {
                continue;
            }
            if (self.distanceToSqr(living) > maxSq) {
                continue;
            }

            Vec3 offset = living.getPosition(partial).subtract(living.position());
            AABB box = living.getBoundingBox().move(offset);

            boolean inReach = box.distanceToSqr(eye) <= reach * reach;
            Integer custom = customColor(living);
            float width = Config.lineWidth;
            int color;
            if (living.hurtTime > 0) {
                color = Config.hurtColor;
            } else if (custom != null) {
                color = custom;
                if (inReach) {
                    width *= 1.8F; // keep the custom color, show reach with a thicker line
                }
            } else {
                color = inReach ? Config.reachColor : Config.normalColor;
            }

            // Depth tested on purpose: boxes are not visible through walls.
            Gizmos.cuboid(box, GizmoStyle.stroke(color, width));
        }
    }
}

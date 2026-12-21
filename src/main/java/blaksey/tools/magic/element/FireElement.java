package blaksey.tools.magic.element;

import blaksey.tools.BlakseySTools;
import blaksey.tools.magic.CastTier;
import blaksey.tools.magic.spell.Spell;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.phys.Vec3;

public final class FireElement implements Element {
	public static final String EXPLOSIVE_SHOT_TAG = "blakseys-tools.staff_fireball";
	public static final String DESTRUCTIVE_SHOT_TAG = "blakseys-tools.destructive";
	public static final String INFERNO_SHOT_TAG = "blakseys-tools.inferno";
	private static final Identifier INFERNO_MODEL = BlakseySTools.id("inferno_staff");
	private static final Identifier NORMAL_MODEL = BlakseySTools.id("fireball_staff");

	@Override
	public Identifier model(boolean empowered) {
		return empowered ? INFERNO_MODEL : NORMAL_MODEL;
	}

	@Override
	public String modeMessage(boolean empowered) {
		return empowered ? "message.blakseys-tools.inferno" : "message.blakseys-tools.normal";
	}

	@Override
	public String readyMessage() {
		return "message.blakseys-tools.destructive_ready";
	}

	@Override
	public Shot createShot(ServerLevel server, Player player, Vec3 direction, CastTier tier, boolean inferno) {
		FireShot shot = FireShot.select(tier, inferno);
		Fireball fireball;
		if (shot == FireShot.STANDARD) {
			fireball = new SmallFireball(server, player, direction);
		} else {
			fireball = largeFireball(server, player, direction, shot.power, inferno, shot.destructive);
		}
		return new Shot(fireball, inferno ? 2.5 : 1.2, new Spell.Cost(shot.cooldownTicks, shot.durabilityCost));
	}

	public LargeFireball createMeteor(ServerLevel server, Player player, Vec3 direction, int power, boolean inferno) {
		return largeFireball(server, player, direction, power, inferno, true);
	}

	private LargeFireball largeFireball(ServerLevel server, Player player, Vec3 direction, int power,
			boolean inferno, boolean destructive) {
		LargeFireball fireball = new LargeFireball(server, player, direction, power);
		fireball.addTag(EXPLOSIVE_SHOT_TAG);
		if (inferno) {
			fireball.addTag(INFERNO_SHOT_TAG);
		}
		if (destructive) {
			fireball.addTag(DESTRUCTIVE_SHOT_TAG);
		}
		return fireball;
	}

	@Override
	public void playCastEffects(ServerLevel server, Player player, Vec3 direction, CastTier tier, boolean inferno) {
		Vec3 burst = player.getEyePosition().add(direction.scale(0.9));
		server.sendParticles(ParticleTypes.FLAME, burst.x, burst.y, burst.z,
				inferno ? 24 : 6, 0.12, 0.12, 0.12, 0.02);
		server.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.GHAST_SHOOT, SoundSource.PLAYERS, 1.0F, !inferno && tier == CastTier.STANDARD ? 1.0F : 0.7F);
	}
}

package blaksey.tools.magic.element.frost;

import blaksey.tools.BlakseySTools;
import blaksey.tools.magic.CastTier;
import blaksey.tools.magic.element.Element;
import blaksey.tools.magic.spell.Spell;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class FrostElement implements Element {
	private static final Identifier NORMAL = BlakseySTools.id("frost_staff");
	private static final Identifier ABSOLUTE_ZERO = BlakseySTools.id("absolute_zero_staff");

	@Override
	public Identifier model(boolean empowered) {
		return empowered ? ABSOLUTE_ZERO : NORMAL;
	}

	@Override
	public String modeMessage(boolean empowered) {
		return empowered ? "message.blakseys-tools.absolute_zero" : "message.blakseys-tools.normal";
	}

	@Override
	public String readyMessage() {
		return "message.blakseys-tools.ice_shard_ready";
	}

	@Override
	public Shot createShot(ServerLevel level, Player player, Vec3 direction, CastTier tier, boolean empowered) {
		int power = switch (tier) {
			case STANDARD -> 1;
			case ENHANCED -> 2;
			case ULTIMATE -> 3;
		};
		float damage = 4 + power * 2 + (empowered ? 4 : 0);
		return new Shot(new IceShard(level, player, damage, empowered), empowered ? 2.5 : 1.8, new Spell.Cost(power));
	}

	@Override
	public void playCastEffects(ServerLevel level, Player player, Vec3 direction, CastTier tier, boolean empowered) {
		Element.showLaunchToOthers(level, player, direction,
				empowered ? ParticleTypes.END_ROD : ParticleTypes.SNOWFLAKE, empowered ? 16 : 8, 0.04);
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ICE_BALL_THROW,
				SoundSource.PLAYERS, 1.0F, empowered ? 0.75F : 1.0F);
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME,
				SoundSource.PLAYERS, 1.2F, empowered ? 0.85F : 1.2F);
	}
}

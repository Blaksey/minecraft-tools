package blaksey.tools.magic.element.frost;

import blaksey.tools.BlakseySTools;
import blaksey.tools.magic.CastTier;
import blaksey.tools.magic.element.Element;
import blaksey.tools.magic.spell.Spell;
import java.util.HashSet;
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
	public Volley createVolley(ServerLevel level, Player player, Vec3 direction, CastTier tier, boolean empowered) {
		FrostShot profile = FrostShot.select(tier, empowered);
		// Only shards from this cast share hits. They release the set when the last shard expires.
		var hits = new HashSet<Integer>();
		var shots = profile.directions(direction, player.getYRot()).stream()
				.map(ray -> new Shot(new IceShard(level, player, profile, hits), ray)).toList();
		return new Volley(shots, profile.speed, new Spell.Cost(profile.cost));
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

package blaksey.tools.client;

import blaksey.tools.BeamPayload;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

final class BeamSound extends AbstractTickableSoundInstance {
	private static final Map<Integer, BeamSound> ACTIVE = new HashMap<>();
	private final ClientLevel level;
	private final BeamPayload.Style style;
	private int remaining;

	private BeamSound(ClientLevel level, BeamPayload.Style style, SoundSource source) {
		super(switch (style) {
			case FIRE -> SoundEvents.FIRE_AMBIENT;
			case SOLAR -> SoundEvents.BEACON_AMBIENT;
			case FROST, ABSOLUTE_ZERO -> SoundEvents.ICE_CRYSTAL_AMBIENT;
		}, source, SoundInstance.createUnseededRandom());
		this.level = level;
		this.style = style;
		looping = true;
		volume = 0.7F;
		pitch = switch (style) {
			case FIRE -> 0.85F;
			case SOLAR -> 1.35F;
			case FROST -> 1.25F;
			case ABSOLUTE_ZERO -> 0.75F;
		};
	}

	static void refresh(Minecraft client, BeamPayload frame) {
		BeamSound sound = ACTIVE.get(frame.caster());
		boolean start = sound == null || sound.isStopped() || sound.style != frame.style() || sound.level != client.level;
		if (start) {
			if (sound != null) {
				sound.stop();
			}
			var caster = client.level.getEntity(frame.caster());
			sound = new BeamSound(client.level, frame.style(), caster == null ? SoundSource.PLAYERS : caster.getSoundSource());
			ACTIVE.put(frame.caster(), sound);
		}
		sound.x = frame.origin().x;
		sound.y = frame.origin().y;
		sound.z = frame.origin().z;
		sound.remaining = 5;
		if (start) {
			client.getSoundManager().play(sound);
		}
	}

	static void expire(Minecraft client) {
		ACTIVE.values().removeIf(sound -> {
			if (sound.level != client.level || --sound.remaining <= 0) {
				sound.stop();
				return true;
			}
			return false;
		});
	}

	@Override
	public void tick() {
		// Position and lifetime are driven by the server's beam frames.
	}
}

package blaksey.tools.client;

import blaksey.tools.FireBeamPayload;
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
	private final boolean solar;
	private int remaining;

	private BeamSound(ClientLevel level, boolean solar, SoundSource source) {
		super(solar ? SoundEvents.BEACON_AMBIENT : SoundEvents.FIRE_AMBIENT,
				source, SoundInstance.createUnseededRandom());
		this.level = level;
		this.solar = solar;
		looping = true;
		volume = 0.7F;
		pitch = solar ? 1.35F : 0.85F;
	}

	static void refresh(Minecraft client, FireBeamPayload frame) {
		BeamSound sound = ACTIVE.get(frame.caster());
		boolean solar = frame.radius() == 0;
		boolean start = sound == null || sound.isStopped() || sound.solar != solar || sound.level != client.level;
		if (start) {
			if (sound != null) {
				sound.stop();
			}
			var caster = client.level.getEntity(frame.caster());
			sound = new BeamSound(client.level, solar, caster == null ? SoundSource.PLAYERS : caster.getSoundSource());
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

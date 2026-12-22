package blaksey.tools.magic.element.frost;

import blaksey.tools.BlakseySTools;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class IceShard extends Projectile implements ItemSupplier {
	private static final int LIFETIME = 40;
	// Transient visuals only. Shards are never saved and the spell book keeps its stable ice_shard ID.
	private static final FrostShot[] PROFILES = FrostShot.values();
	private static final EntityDataAccessor<Integer> PROFILE =
			SynchedEntityData.defineId(IceShard.class, EntityDataSerializers.INT);
	private static final ResourceKey<EntityType<?>> KEY =
			ResourceKey.create(Registries.ENTITY_TYPE, BlakseySTools.id("ice_shard"));
	public static final EntityType<IceShard> TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, KEY,
			EntityType.Builder.<IceShard>of(IceShard::new, MobCategory.MISC)
					.sized(0.2F, 0.2F).noSave().noSummon().updateInterval(1).build(KEY));

	public static void initialize() {}

	private ItemStack visual;
	private Set<Integer> hits;

	private IceShard(EntityType<? extends IceShard> type, Level level) {
		super(type, level);
	}

	IceShard(ServerLevel level, Player player, FrostShot profile, Set<Integer> hits) {
		this(TYPE, level);
		setOwner(player);
		this.hits = hits;
		entityData.set(PROFILE, profile.ordinal());
	}

	private FrostShot profile() {
		return PROFILES[entityData.get(PROFILE)];
	}

	@Override
	public ItemStack getItem() {
		var item = profile() == FrostShot.GLACIER ? Items.BLUE_ICE : Items.PRISMARINE_CRYSTALS;
		if (visual == null || !visual.is(item)) {
			visual = new ItemStack(item);
		}
		return visual;
	}

	public float visualScale() {
		return profile().scale;
	}

	public boolean isSpear() {
		return profile() == FrostShot.SPEAR;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(PROFILE, FrostShot.ICICLE.ordinal());
	}

	@Override
	public void tick() {
		super.tick();
		Vec3 start = position();
		Vec3 next = start.add(getDeltaMovement());
		FrostShot profile = profile();
		if (level().isClientSide()) {
			// Leave the first two flight segments clear of lingering snow.
			if (tickCount > 2 && (profile != FrostShot.BARRAGE || tickCount % 3 == 0)) {
				level().addParticle(ParticleTypes.SNOWFLAKE, start.x, start.y, start.z, 0, 0, 0);
				if (profile == FrostShot.GLACIER && tickCount > 4) {
					for (int i = 0; i < 6; i++) {
						double angle = tickCount * 0.45 + i * Math.TAU / 6;
						level().addParticle(ParticleTypes.END_ROD, start.x + Math.cos(angle) * 1.6,
								start.y, start.z + Math.sin(angle) * 1.6, 0, 0, 0);
					}
				}
			}
			setPos(next);
			return;
		}
		ServerLevel server = (ServerLevel) level();
		if (hits == null || tickCount > LIFETIME || !(getOwner() instanceof Player player)
				|| !server.isLoaded(BlockPos.containing(next))) {
			discard();
			return;
		}

		// Clip before testing mobs so a fast shard can pierce a crowd but never cross a wall.
		var block = server.clip(new ClipContext(start, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
		Vec3 end = block.getLocation();
		LivingEntity first = null;
		Vec3 contact = end;
		for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(0.01))) {
			if (target == player || !canHitEntity(target) || !target.isAlive()
					|| (target instanceof Player other && !player.canHarmPlayer(other))) {
				continue;
			}
			AABB box = target.getBoundingBox();
			Vec3 hit = box.contains(start) ? start : box.clip(start, end).orElse(null);
			if (hit == null) {
				continue;
			}
			if (profile.radius > 0) {
				if (first == null || start.distanceToSqr(hit) < start.distanceToSqr(contact)) {
					first = target;
					contact = hit;
				}
			} else if (strike(server, player, target)) {
				impact(server, hit);
			}
		}
		setPos(contact);
		if (first != null || block.getType() == HitResult.Type.BLOCK) {
			if (profile.radius > 0) {
				// Trace splash from just outside the struck face, never from inside the wall.
				Vec3 center = first != null ? contact : contact.add(block.getDirection().getUnitVec3().scale(0.01));
				burst(server, player, center, first);
			} else {
				impact(server, end);
			}
			discard();
		}
	}

	private boolean strike(ServerLevel server, Player player, LivingEntity target) {
		FrostShot profile = profile();
		return hits.add(target.getId()) && FreezeEffect.hit(server, player, target,
				damageSources().thrown(this, player), profile.damage, profile.empowered);
	}

	private void burst(ServerLevel server, Player player, Vec3 center, LivingEntity direct) {
		FrostShot profile = profile();
		FreezeEffect.showBurst(server, center, profile.radius);
		server.playSound(null, center.x, center.y, center.z, SoundEvents.ICE_BALL_BREAK,
				SoundSource.PLAYERS, 2.0F, profile == FrostShot.GLACIER ? 0.55F : 0.9F);
		if (profile == FrostShot.GLACIER) {
			server.playSound(null, center.x, center.y, center.z, SoundEvents.GENERIC_EXPLODE.value(),
					SoundSource.PLAYERS, 3.0F, 0.6F);
		}
		if (direct != null) {
			strike(server, player, direct);
		}
		double size = profile.radius * 2;
		for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(center, size, size, size))) {
			if (target == player || !target.isAlive() || !canHitEntity(target) || hits.contains(target.getId())) {
				continue;
			}
			if (FreezeEffect.exposed(server, player, center, target, profile.radius)) {
				strike(server, player, target);
			}
		}
	}

	private void impact(ServerLevel server, Vec3 hit) {
		server.sendParticles(ParticleTypes.SNOWFLAKE, hit.x, hit.y, hit.z, 14, 0.15, 0.15, 0.15, 0.08);
		server.playSound(null, hit.x, hit.y, hit.z, SoundEvents.ICE_BALL_BREAK, SoundSource.PLAYERS, 0.6F, 1.5F);
	}
}

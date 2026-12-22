package blaksey.tools.magic.element.frost;

import blaksey.tools.BlakseySTools;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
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
	private static final ResourceKey<EntityType<?>> KEY =
			ResourceKey.create(Registries.ENTITY_TYPE, BlakseySTools.id("ice_shard"));
	public static final EntityType<IceShard> TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, KEY,
			EntityType.Builder.<IceShard>of(IceShard::new, MobCategory.MISC)
					.sized(0.2F, 0.2F).noSave().noSummon().updateInterval(1).build(KEY));

	public static void initialize() {}

	private final ItemStack crystal = new ItemStack(Items.PRISMARINE_CRYSTALS);
	private final Set<Integer> pierced = new HashSet<>();
	private float damage;
	private boolean empowered;

	private IceShard(EntityType<? extends IceShard> type, Level level) {
		super(type, level);
	}

	IceShard(ServerLevel level, Player player, float damage, boolean empowered) {
		this(TYPE, level);
		setOwner(player);
		this.damage = damage;
		this.empowered = empowered;
	}

	@Override
	public ItemStack getItem() {
		return crystal;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {}

	@Override
	public void tick() {
		super.tick();
		Vec3 start = position();
		Vec3 next = start.add(getDeltaMovement());
		if (level().isClientSide()) {
			// Leave the first two flight segments clear of lingering snow.
			if (tickCount > 2) {
				level().addParticle(ParticleTypes.SNOWFLAKE, start.x, start.y, start.z, 0, 0, 0);
			}
			setPos(next);
			return;
		}
		ServerLevel server = (ServerLevel) level();
		if (tickCount > LIFETIME || !(getOwner() instanceof Player player)
				|| !server.isLoaded(BlockPos.containing(next))) {
			discard();
			return;
		}

		// Clip before testing mobs so a fast shard can pierce a crowd but never cross a wall.
		var block = server.clip(new ClipContext(start, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
		Vec3 end = block.getLocation();
		for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(0.01))) {
			if (target == player || !canHitEntity(target) || pierced.contains(target.getId())
					|| (target instanceof Player other && !player.canHarmPlayer(other))) {
				continue;
			}
			AABB box = target.getBoundingBox();
			Vec3 hit = box.contains(start) ? start : box.clip(start, end).orElse(null);
			if (hit != null) {
				pierced.add(target.getId());
				if (FreezeEffect.hit(server, player, target, damageSources().thrown(this, player), damage, empowered)) {
					impact(server, hit);
				}
			}
		}
		setPos(end);
		if (block.getType() == HitResult.Type.BLOCK) {
			impact(server, end);
			discard();
		}
	}

	private void impact(ServerLevel server, Vec3 hit) {
		server.sendParticles(ParticleTypes.SNOWFLAKE, hit.x, hit.y, hit.z, 14, 0.15, 0.15, 0.15, 0.08);
		server.playSound(null, hit.x, hit.y, hit.z, SoundEvents.ICE_BALL_BREAK, SoundSource.PLAYERS, 0.6F, 1.5F);
	}
}

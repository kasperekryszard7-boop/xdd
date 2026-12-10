package com.wojan.shop;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.network.NetworkHooks;

/** Rzucona szklanka: po uderzeniu w cokolwiek rozbija sie na kawalki (a plyn sie rozchlapuje). */
public class ThrownGlass extends ThrowableItemProjectile {
	public ThrownGlass(EntityType<? extends ThrownGlass> type, Level level) {
		super(type, level);
	}

	public ThrownGlass(Level level, LivingEntity owner) {
		super(WojanShopMod.THROWN_GLASS.get(), owner, level);
	}

	@Override
	protected Item getDefaultItem() {
		return WojanShopMod.SZKLANKA_WOJANKA_ITEM.get();
	}

	@Override
	protected void onHit(HitResult result) {
		super.onHit(result);
		if (this.level() instanceof ServerLevel server) {
			GlassActions.shatter(server, getX(), getY(), getZ(), getItem());
			this.discard();
		}
	}

	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}
}

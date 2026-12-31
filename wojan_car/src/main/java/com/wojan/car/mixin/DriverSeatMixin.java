package com.wojan.car.mixin;

import com.wojan.car.WojanCarMod;
import io.github.foundationgames.automobility.entity.AutomobileEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Automobility sadza kierowce na srodku auta. W Wojankowozie przesuwamy go na lewy fotel.
 * m_19956_ to nazwa positionRider w gotowej grze, druga nazwa dziala w srodowisku deweloperskim.
 */
@Mixin(AutomobileEntity.class)
public abstract class DriverSeatMixin {
	@Inject(method = {"m_19956_", "positionRider"}, at = @At("TAIL"), remap = false)
	private void wojanCar$driverSeat(Entity passenger, Entity.MoveFunction move, CallbackInfo info) {
		AutomobileEntity car = (AutomobileEntity) (Object) this;
		if (passenger != car.getFirstPassenger()
				|| !car.getFrame().getId().equals(WojanCarMod.rl("wojankowoz"))) {
			return;
		}
		// w blokach: +X to lewa strona auta, -Z to do tylu
		Vec3 seat = new Vec3(0.70, 0, -0.39).yRot((float) Math.toRadians(-car.getYRot()));
		move.accept(passenger, passenger.getX() + seat.x, passenger.getY(), passenger.getZ() + seat.z);
	}
}

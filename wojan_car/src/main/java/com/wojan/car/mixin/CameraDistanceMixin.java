package com.wojan.car.mixin;

import com.wojan.car.WojanCarMod;
import io.github.foundationgames.automobility.entity.AutomobileEntity;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * W Wojankowozie kamera z trzeciej osoby stoi dalej (zwykle 4 bloki).
 * Gra nadal sama przybliza ja przy scianach. m_90566_ to getMaxZoom w gotowej grze.
 */
@Mixin(Camera.class)
public abstract class CameraDistanceMixin {
	@ModifyVariable(method = {"m_90566_", "getMaxZoom"}, at = @At("HEAD"), argsOnly = true, remap = false)
	private double wojanCar$fartherCamera(double distance) {
		Entity viewer = Minecraft.getInstance().getCameraEntity();
		if (viewer != null && viewer.getVehicle() instanceof AutomobileEntity car
				&& car.getFrame().getId().equals(WojanCarMod.rl("wojankowoz"))) {
			return 12.0;
		}
		return distance;
	}
}

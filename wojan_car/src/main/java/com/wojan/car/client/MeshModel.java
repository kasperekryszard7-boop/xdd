package com.wojan.car.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wojan.car.WojanCarMod;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

/**
 * Model z siatki trojkatow (plik .bin z tools/convert.py).
 * Format: int liczba trojkatow, potem na kazdy wierzcholek float x, y, z (bloki), u, v.
 */
public class MeshModel extends Model {
	private final float[] data;
	private final float[] normals;

	public MeshModel(String name) {
		super(RenderType::entityCutoutNoCull);
		String path = "/assets/" + WojanCarMod.MODID + "/models/" + name + ".bin";
		try (InputStream stream = MeshModel.class.getResourceAsStream(path)) {
			if (stream == null) {
				throw new IOException("Brak pliku " + path);
			}
			DataInputStream in = new DataInputStream(stream);
			int triangles = in.readInt();
			data = new float[triangles * 15];
			for (int i = 0; i < data.length; i++) {
				data[i] = in.readFloat();
			}
			normals = new float[triangles * 3];
			for (int t = 0; t < triangles; t++) {
				int o = t * 15;
				Vector3f a = new Vector3f(data[o], data[o + 1], data[o + 2]);
				Vector3f b = new Vector3f(data[o + 5], data[o + 6], data[o + 7]).sub(a);
				Vector3f c = new Vector3f(data[o + 10], data[o + 11], data[o + 12]).sub(a);
				Vector3f n = b.cross(c).normalize();
				normals[t * 3] = n.x;
				normals[t * 3 + 1] = n.y;
				normals[t * 3 + 2] = n.z;
			}
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	@Override
	public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay,
			float red, float green, float blue, float alpha) {
		Matrix4f position = pose.last().pose();
		Matrix3f normal = pose.last().normal();
		for (int t = 0; t < data.length / 15; t++) {
			// Minecraft rysuje czworokaty, wiec ostatni wierzcholek trojkata idzie dwa razy
			for (int corner = 0; corner < 4; corner++) {
				int o = t * 15 + Math.min(corner, 2) * 5;
				buffer.vertex(position, data[o], data[o + 1], data[o + 2])
						.color(red, green, blue, alpha)
						.uv(data[o + 3], data[o + 4])
						.overlayCoords(overlay)
						.uv2(light)
						.normal(normal, normals[t * 3], normals[t * 3 + 1], normals[t * 3 + 2])
						.endVertex();
			}
		}
	}
}

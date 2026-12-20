package de.derpvpclient.lostchapters.client.coast;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Darstellungs-Zustand der Küstenvögel. */
public class CoastBirdState extends LivingEntityRenderState {
	public float flap;
	public float flapSpeed;
	public boolean probing;
	public boolean inWater;
}

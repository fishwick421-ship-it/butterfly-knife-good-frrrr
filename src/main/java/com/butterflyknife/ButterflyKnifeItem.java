package com.butterflyknife;

import java.util.List;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Kosmetisches Butterfly-Messer.
 *
 * Der Zustand "offen/zu" steckt im Custom-Model-Data-Flag 0. Die Item-Definition
 * (assets/butterflyknife/items/butterfly_knife.json) waehlt daran das Modell aus.
 * Leuchten im offenen Zustand: vanilla Enchantment-Glint (kostet praktisch nichts).
 * Partikel: nur ein kleiner Schub beim Umschalten und ein einzelner Funke alle ~0,6 s,
 * und zwar nur, solange das Messer offen in der Haupthand liegt.
 */
public class ButterflyKnifeItem extends Item {
	private static final int AMBIENT_INTERVAL_TICKS = 12;

	public ButterflyKnifeItem(Properties properties) {
		super(properties);
	}

	public static boolean isOpen(ItemStack stack) {
		CustomModelData data = stack.get(DataComponents.CUSTOM_MODEL_DATA);
		return data != null && Boolean.TRUE.equals(data.getBoolean(0));
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		boolean open = !isOpen(stack);

		stack.set(DataComponents.CUSTOM_MODEL_DATA,
				new CustomModelData(List.of(), List.of(open), List.of(), List.of()));
		if (open) {
			stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
		} else {
			stack.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
		}

		if (level instanceof ServerLevel server) {
			Vec3 pos = player.getEyePosition().add(player.getLookAngle().scale(0.7));
			server.playSound(null, player.getX(), player.getY(), player.getZ(),
					open ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE,
					SoundSource.PLAYERS, 0.5f, open ? 1.8f : 1.5f);
			// Kleiner Partikel-Schub: wenige Partikel, damit es auch auf schwachen PCs fluessig bleibt.
			server.sendParticles(ParticleTypes.WAX_ON, pos.x, pos.y, pos.z, open ? 6 : 3, 0.15, 0.15, 0.15, 0.0);
			if (open) {
				server.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 2, 0.1, 0.1, 0.1, 0.02);
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
		if (slot != EquipmentSlot.MAINHAND || !isOpen(stack)) {
			return;
		}
		if (entity.tickCount % AMBIENT_INTERVAL_TICKS != 0) {
			return;
		}
		level.sendParticles(ParticleTypes.WAX_ON,
				entity.getX(), entity.getY() + 1.0, entity.getZ(), 1, 0.35, 0.3, 0.35, 0.0);
	}
}

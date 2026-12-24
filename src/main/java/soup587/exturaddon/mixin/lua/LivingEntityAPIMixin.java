package soup587.exturaddon.mixin.lua;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import org.figuramc.figura.lua.LuaNotNil;
import org.figuramc.figura.lua.LuaWhitelist;
import org.figuramc.figura.lua.api.entity.EntityAPI;
import org.figuramc.figura.lua.api.entity.LivingEntityAPI;
import org.figuramc.figura.lua.api.world.BlockStateAPI;
import org.figuramc.figura.lua.api.world.WorldAPI;
import org.figuramc.figura.lua.docs.LuaMethodDoc;
import org.luaj.vm2.LuaError;
import org.spongepowered.asm.mixin.Mixin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Mixin(value = LivingEntityAPI.class, remap = false)
public abstract class LivingEntityAPIMixin extends EntityAPI<LivingEntity> {

	public LivingEntityAPIMixin(LivingEntity entity) {
		super(entity);
	}

	@LuaWhitelist
	@LuaMethodDoc("exturaddon.living_entity.get_stood_block")
	public BlockStateAPI getStoodOnBlock(boolean minfluencing) {
		if (!minfluencing) return new BlockStateAPI(entity.getBlockStateOn(),entity.getOnPos());
		BlockPos pos = entity.getBlockPosBelowThatAffectsMyMovement();
		return new BlockStateAPI(WorldAPI.getCurrentWorld().getBlockState(pos),pos);
	}

	@LuaWhitelist
	@LuaMethodDoc("exturaddon.living_entity.get_speed")
	public float getSpeed() {
		return entity.getSpeed();
	}

	public AttributeInstance getAttribute(String id) {
		ResourceLocation rl = ResourceLocation.tryParse(id);
		if (rl == null) throw new LuaError(id + " is not a valid resource location");
		Optional<Holder.Reference<Attribute>> holder = BuiltInRegistries.ATTRIBUTE.getHolder(rl);
		if (holder.isEmpty()) return null;
		AttributeInstance attribute = entity.getAttribute(holder.get());
		return attribute;
	}

	@LuaWhitelist
	@LuaMethodDoc("exturaddon.living_entity.get_attributes")
	public Map<String, Map<String, Object>> getAttributes() {
		Map<String, Map<String, Object>> list = new HashMap<>();
		for (AttributeInstance attribute : entity.getAttributes().getSyncableAttributes()) {
			Map<String, Object> attrMap = new HashMap<>();
			attrMap.put("base", attribute.getBaseValue());
			Map<String, Map<String, Object>> modMap = new HashMap<>();
			for (AttributeModifier modifier : attribute.getModifiers()) {
				Map<String, Object> mod = new HashMap<>();
				mod.put("value", modifier.amount());
				mod.put("operation", modifier.operation().getSerializedName());
				modMap.put(modifier.id().toString(),mod);
			}
			attrMap.put("modifiers", modMap);
			attrMap.put("value", attribute.getValue());
			list.put(attribute.getAttribute().unwrapKey().get().location().toString(), attrMap);
		}
		return list;
	}

	@LuaWhitelist
	@LuaMethodDoc("exturaddon.living_entity.has_attribute")
	public boolean hasAttribute(@LuaNotNil String id) {
		return getAttribute(id) != null;
	}

	@LuaWhitelist
	@LuaMethodDoc("exturaddon.living_entity.get_attribute_base_value")
	public double getAttributeBaseValue(@LuaNotNil String id) {
		AttributeInstance attribute = getAttribute(id);
		if (attribute == null) return -1.0;
		return attribute.getBaseValue();
	}

	@LuaWhitelist
	@LuaMethodDoc("exturaddon.living_entity.get_attribute_value")
	public double getAttributeValue(@LuaNotNil String id) {
		AttributeInstance attribute = getAttribute(id);
		if (attribute == null) return -1.0;
		return attribute.getValue();
	}
}

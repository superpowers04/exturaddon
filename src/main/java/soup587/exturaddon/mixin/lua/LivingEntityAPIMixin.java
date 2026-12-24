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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Mixin(value = LivingEntityAPI.class, remap = false)
public abstract class LivingEntityAPIMixin extends EntityAPI<LivingEntity> {

	public LivingEntityAPIMixin(LivingEntity entity) {
		super(entity);
	}

	@LuaWhitelist
	@LuaMethodDoc("exturaddon.living_entity.get_speed")
	public float getSpeed() {
		return entity.getSpeed();
	}

	public AttributeInstance getAttributeInternal(String id) {
		ResourceLocation rl = ResourceLocation.tryParse(id);
		if (rl == null) throw new LuaError(id + " is not a valid resource location");
		Optional<Holder.Reference<Attribute>> holder = BuiltInRegistries.ATTRIBUTE.getHolder(rl);
		if (holder.isEmpty()) return null;
		AttributeInstance attribute = entity.getAttribute(holder.get());
		return attribute;
	}

	@LuaWhitelist
	@LuaMethodDoc("exturaddon.living_entity.get_attribute")
	public Map<String, Object> getAttribute(@LuaNotNil String id) {
		AttributeInstance attribute = getAttributeInternal(id);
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
		return attrMap;
	}

	@LuaWhitelist
	@LuaMethodDoc("exturaddon.living_entity.get_attributes")
	public Set<String> getAttributes() {
		Set<String> list = new HashSet<>();
		for (AttributeInstance attribute : entity.getAttributes().getSyncableAttributes()) {
			list.add(attribute.getAttribute().unwrapKey().get().location().toString());
		}
		return list;
	}

	@LuaWhitelist
	@LuaMethodDoc("exturaddon.living_entity.has_attribute")
	public boolean hasAttribute(@LuaNotNil String id) {
		return getAttributeInternal(id) != null;
	}

	@LuaWhitelist
	@LuaMethodDoc("exturaddon.living_entity.get_attribute_base_value")
	public double getAttributeBaseValue(@LuaNotNil String id) {
		AttributeInstance attribute = getAttributeInternal(id);
		if (attribute == null) return -1.0;
		return attribute.getBaseValue();
	}

	@LuaWhitelist
	@LuaMethodDoc("exturaddon.living_entity.get_attribute_value")
	public double getAttributeValue(@LuaNotNil String id) {
		AttributeInstance attribute = getAttributeInternal(id);
		if (attribute == null) return -1.0;
		return attribute.getValue();
	}
}

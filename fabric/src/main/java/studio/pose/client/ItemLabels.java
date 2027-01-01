package studio.pose.client;

import java.lang.reflect.Method;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;


public final class ItemLabels {
    private static boolean resolved;
    private static Method gunIndex;
    public static Component name(ItemStack stack) {
        if(!stack.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME) && data(stack).contains("GunId")) {
            try {
                if(!resolved) {resolved=true;gunIndex=Class.forName("com.tacz.guns.api.TimelessAPI").getMethod("getClientGunIndex",Identifier.class);}
                Identifier id=Identifier.tryParse(data(stack).getStringOr("GunId",""));
                if(gunIndex!=null && id!=null && gunIndex.invoke(null,id) instanceof Optional<?> index && index.isPresent()) {
                    Object text=index.get().getClass().getMethod("getName").invoke(index.get());
                    if(text instanceof String key && !key.isBlank()) return Component.translatable(key);
                }
            } catch(ReflectiveOperationException | LinkageError | RuntimeException ignored) {}
        }
        try {return stack.getHoverName();}catch(RuntimeException | LinkageError ignored) {return Component.literal(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());}
    }
    public static net.minecraft.nbt.CompoundTag data(ItemStack stack){return stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag();}
    private ItemLabels() {}
}

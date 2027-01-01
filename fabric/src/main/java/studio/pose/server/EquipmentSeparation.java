package studio.pose.server;

import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import studio.pose.data.ActorTransform;


public final class EquipmentSeparation {
    public interface Recovery { CompoundTag pose$equipment(); void pose$equipment(CompoundTag tag); }
    private static final String RECOVERY="posestudio:equipment";
    final LivingEntity actor;
    final List<ItemEntity> props=new ArrayList<>();
    private final CompoundTag snapshot=new CompoundTag();
    private boolean detached;
    EquipmentSeparation(LivingEntity actor,ActorTransform transform) {
        this.actor=actor;
        snapshot.putInt("slot",actor instanceof Player p?p.getInventory().getSelectedSlot():-1);
        snapshot.put("main",ItemStack.OPTIONAL_CODEC.encodeStart(actor.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE),actor.getMainHandItem()).getOrThrow());
        snapshot.put("off",ItemStack.OPTIONAL_CODEC.encodeStart(actor.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE),actor.getOffhandItem()).getOrThrow());
        for(boolean off:new boolean[]{false,true}) {
            ItemStack original=off?actor.getOffhandItem():actor.getMainHandItem();if(original.isEmpty()) continue;
            ItemStack display=original.copy();display.setCount(1);
            double side=off?-1.2:1.2,yaw=Math.toRadians(transform.yaw());
            var prop=new ItemEntity(actor.level(),transform.x()+Math.cos(yaw)*side,transform.y()+Math.max(.6,actor.getBbHeight()*.55),transform.z()+Math.sin(yaw)*side,display);
            prop.setPickUpDelay(Integer.MAX_VALUE);prop.setUnlimitedLifetime();props.add(prop);
        }
    }
    void detach() {
        if(detached || props.isEmpty()) return;
        ((Recovery)actor).pose$equipment(snapshot.copy());
        actor.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);actor.setItemSlot(EquipmentSlot.OFFHAND,ItemStack.EMPTY);detached=true;sync(actor);
    }
    void restore() {if(detached) {recover(actor);detached=false;}}
    static void recover(LivingEntity actor) {
        if(((Recovery)actor).pose$equipment().isEmpty()) return;
        CompoundTag saved=((Recovery)actor).pose$equipment();
        restoreSlot(actor,EquipmentSlot.MAINHAND,ItemStack.OPTIONAL_CODEC.parse(actor.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE),saved.getCompoundOrEmpty("main")).getOrThrow(),saved.getIntOr("slot",-1));
        restoreSlot(actor,EquipmentSlot.OFFHAND,ItemStack.OPTIONAL_CODEC.parse(actor.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE),saved.getCompoundOrEmpty("off")).getOrThrow(),40);
        ((Recovery)actor).pose$equipment(new CompoundTag());
        sync(actor);
    }
    private static void sync(LivingEntity actor) {

        if(actor.level() instanceof net.minecraft.server.level.ServerLevel level) {
            var equipment=List.of(com.mojang.datafixers.util.Pair.of(EquipmentSlot.MAINHAND,actor.getMainHandItem().copy()),com.mojang.datafixers.util.Pair.of(EquipmentSlot.OFFHAND,actor.getOffhandItem().copy()));
            level.getChunkSource().sendToTrackingPlayersAndSelf(actor,new net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket(actor.getId(),equipment));
            if(actor instanceof net.minecraft.server.level.ServerPlayer player) player.inventoryMenu.broadcastChanges();
        }
    }
    private static void restoreSlot(LivingEntity actor,EquipmentSlot slot,ItemStack stack,int index) {
        if(stack.isEmpty()) return;
        if(actor instanceof Player p) {

            if(index<0 || index>=p.getInventory().getContainerSize()) return;
            if(p.getInventory().getItem(index).isEmpty()) p.getInventory().setItem(index,stack);
            else if(!p.getInventory().add(stack) && !stack.isEmpty()) p.drop(stack,false);
            p.inventoryMenu.broadcastChanges();
        } else actor.setItemSlot(slot,stack);
    }
}

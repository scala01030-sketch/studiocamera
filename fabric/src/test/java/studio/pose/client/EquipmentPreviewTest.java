package studio.pose.client;

import java.util.UUID;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.entity.EquipmentSlot.*;
import static org.junit.jupiter.api.Assertions.*;
import studio.pose.data.ActorTransform;

class EquipmentPreviewTest {
    @BeforeAll static void bootstrap() {
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }

    @Test void catalogCopiesDoNotLeakOutsideTheRenderOrThroughUndo() {
        var state = new ActorState(UUID.randomUUID(),new ActorTransform(0,0,0,0,0));
        state.frozen=true;
        var display = state.equipment;
        ItemStack source = new ItemStack(Items.APPLE,17);
        source.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal("marker"));
        var entry = studio.pose.data.PlacementSpec.item(source);
        var stack = entry.stack();
        stack.setCount(5);
        assertEquals(17,entry.stack().getCount());
        display.put(MAINHAND,stack);
        Runnable undo = display.snapshot();
        display.put(OFFHAND,new ItemStack(Items.SHIELD));
        assertNull(EquipmentPreview.lookup(null,MAINHAND));
        EquipmentPreview.during(null,state,()->{
            assertNull(EquipmentPreview.lookup(new Object(),MAINHAND));
            var hand = EquipmentPreview.lookup(null,MAINHAND);
            assertEquals("marker",hand.getHoverName().getString());
            assertEquals(1,hand.getCount());
            hand.setCount(0);
            assertEquals(1,EquipmentPreview.lookup(null,MAINHAND).getCount());
            assertTrue(EquipmentPreview.lookup(null,OFFHAND).is(Items.SHIELD));
            return null;
        });
        undo.run();
        assertThrows(IllegalStateException.class,()-> EquipmentPreview.during(null,state,()->{
            assertNull(EquipmentPreview.lookup(null,OFFHAND));
            assertTrue(EquipmentPreview.lookup(null,MAINHAND).is(Items.APPLE));
            throw new IllegalStateException("renderer");
        }));
        assertNull(EquipmentPreview.lookup(null,MAINHAND));
        assertEquals(17,source.getCount());
        assertEquals(5,stack.getCount());
        display.clear();
        EquipmentPreview.during(null,state,()->{assertNull(EquipmentPreview.lookup(null,MAINHAND));return null;});
    }
}

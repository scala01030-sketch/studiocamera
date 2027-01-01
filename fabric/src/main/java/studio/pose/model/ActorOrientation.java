package studio.pose.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import studio.pose.client.StudioState;


public final class ActorOrientation {
    private ActorOrientation() {}
    public static org.joml.Quaternionf rotation(studio.pose.data.ActorTransform t) {return new org.joml.Quaternionf().rotationY((float)Math.toRadians(-t.yaw())).rotateX((float)Math.toRadians(t.pitch())).rotateZ((float)Math.toRadians(t.roll()));}
    public static net.minecraft.world.phys.Vec3 point(Entity e,net.minecraft.world.phys.Vec3 point,boolean inverse) {
        var s=StudioState.INSTANCE;var a=s.actors.get(e.getUUID());if(!s.active || a==null || !a.frozen) return point;
        var relative=point.subtract(e.position());var vector=new org.joml.Vector3f((float)relative.x,(float)relative.y,(float)relative.z);var q=rotation(a.transform);if(inverse) q.conjugate();q.transform(vector);return e.position().add(vector.x,vector.y,vector.z);
    }
    public static net.minecraft.client.renderer.entity.state.EntityRenderState extract(Entity entity,java.util.function.Supplier<net.minecraft.client.renderer.entity.state.EntityRenderState> original) {
        var s=StudioState.INSTANCE;var actor=s.actors.get(entity.getUUID());
        if(!(s.active||s.entering())||actor==null||!actor.frozen)return original.get();
        float yaw=entity.getYRot(),yawOld=entity.yRotO,pitch=entity.getXRot(),pitchOld=entity.xRotO;
        LivingEntity living=entity instanceof LivingEntity l?l:null;
        float body=living==null?0:living.yBodyRot,bodyOld=living==null?0:living.yBodyRotO,head=living==null?0:living.yHeadRot,headOld=living==null?0:living.yHeadRotO;
        try {
            entity.setYRot(0);entity.yRotO=0;entity.setXRot(0);entity.xRotO=0;
            if(living!=null)living.yBodyRot=living.yBodyRotO=living.yHeadRot=living.yHeadRotO=0;
            return studio.pose.client.EquipmentPreview.during(entity, actor, original);
        } finally {
            entity.setYRot(yaw);entity.yRotO=yawOld;entity.setXRot(pitch);entity.xRotO=pitchOld;
            if(living!=null){living.yBodyRot=body;living.yBodyRotO=bodyOld;living.yHeadRot=head;living.yHeadRotO=headOld;}
        }
    }
}

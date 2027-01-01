package studio.pose.network;

import java.util.*;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import studio.pose.data.*;
import studio.pose.server.FreezeService;

public final class StudioNetwork {
    public static final int BEGIN=0,END=1,FREEZE=2,RELEASE=3,MOVE=4,PLACE=5,REMOVE=6;
    public record Entry(UUID actor,ActorTransform transform) {}
    public record Request(int action,UUID actor,ActorTransform transform) implements CustomPacketPayload {
        public static final Type<Request> TYPE=new Type<>(Identifier.fromNamespaceAndPath("studiocamera","pose_request"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Request> CODEC=StreamCodec.of(Request::encode,Request::decode);
        public Type<Request> type(){return TYPE;}
        static void encode(RegistryFriendlyByteBuf b,Request r){b.writeVarInt(r.action);b.writeUUID(r.actor);writeTransform(b,r.transform);}
        static Request decode(RegistryFriendlyByteBuf b){return new Request(b.readVarInt(),b.readUUID(),readTransform(b));}
    }
    public record Reply(int action,UUID actor,ActorTransform transform,String error) implements CustomPacketPayload {
        public static final Type<Reply> TYPE=new Type<>(Identifier.fromNamespaceAndPath("studiocamera","pose_reply"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Reply> CODEC=StreamCodec.of((b,r)->{Request.encode(b,new Request(r.action,r.actor,r.transform));b.writeUtf(r.error,512);},b->{var r=Request.decode(b);return new Reply(r.action,r.actor,r.transform,b.readUtf(512));});
        public Type<Reply> type(){return TYPE;}
    }
    public record BatchRequest(boolean enter,List<Entry> actors) implements CustomPacketPayload {
        public static final Type<BatchRequest> TYPE=new Type<>(Identifier.fromNamespaceAndPath("studiocamera","pose_batch"));
        public static final StreamCodec<RegistryFriendlyByteBuf,BatchRequest> CODEC=StreamCodec.of((b,r)->{b.writeBoolean(r.enter);entries(b,r.actors);},b->new BatchRequest(b.readBoolean(),entries(b)));
        public Type<BatchRequest> type(){return TYPE;}
    }
    public record BatchReply(boolean enter,List<Entry> actors,String error) implements CustomPacketPayload {
        public static final Type<BatchReply> TYPE=new Type<>(Identifier.fromNamespaceAndPath("studiocamera","pose_batch_reply"));
        public static final StreamCodec<RegistryFriendlyByteBuf,BatchReply> CODEC=StreamCodec.of((b,r)->{b.writeBoolean(r.enter);entries(b,r.actors);b.writeUtf(r.error,512);},b->new BatchReply(b.readBoolean(),entries(b),b.readUtf(512)));
        public Type<BatchReply> type(){return TYPE;}
    }
    public record PlaceRequest(PlacementSpec source,ActorTransform transform) implements CustomPacketPayload {
        public static final Type<PlaceRequest> TYPE=new Type<>(Identifier.fromNamespaceAndPath("studiocamera","pose_place"));
        public static final StreamCodec<RegistryFriendlyByteBuf,PlaceRequest> CODEC=StreamCodec.of((b,r)->{
            b.writeEnum(r.source.kind());b.writeIdentifier(r.source.type());b.writeUUID(r.source.source());ItemStack.OPTIONAL_STREAM_CODEC.encode(b,r.source.stack());writeTransform(b,r.transform);
        },b->{var kind=b.readEnum(PlacementSpec.Kind.class);var type=b.readIdentifier();var owner=b.readUUID();var stack=ItemStack.OPTIONAL_STREAM_CODEC.decode(b);return new PlaceRequest(new PlacementSpec(kind,type,stack,owner),readTransform(b));});
        public Type<PlaceRequest> type(){return TYPE;}
    }
    public record ScenePropsReply(List<Entry> actors) implements CustomPacketPayload {
        public static final Type<ScenePropsReply> TYPE=new Type<>(Identifier.fromNamespaceAndPath("studiocamera","pose_props"));
        public static final StreamCodec<RegistryFriendlyByteBuf,ScenePropsReply> CODEC=StreamCodec.of((b,r)->entries(b,r.actors),b->new ScenePropsReply(entries(b)));
        public Type<ScenePropsReply> type(){return TYPE;}
    }
    private static void writeTransform(RegistryFriendlyByteBuf b,ActorTransform t){b.writeDouble(t.x());b.writeDouble(t.y());b.writeDouble(t.z());b.writeFloat(t.yaw());b.writeFloat(t.pitch());b.writeFloat(t.roll());}
    private static ActorTransform readTransform(RegistryFriendlyByteBuf b){return new ActorTransform(b.readDouble(),b.readDouble(),b.readDouble(),b.readFloat(),b.readFloat(),b.readFloat());}
    private static void entries(RegistryFriendlyByteBuf b,List<Entry> entries){b.writeVarInt(entries.size());for(var e:entries){b.writeUUID(e.actor);writeTransform(b,e.transform);}}
    private static List<Entry> entries(RegistryFriendlyByteBuf b){int count=b.readVarInt();if(count<0||count>studio.pose.StudioConfig.MAX_BATCH)throw new IllegalArgumentException("Invalid studio batch size");var entries=new ArrayList<Entry>();for(int i=0;i<count;i++)entries.add(new Entry(b.readUUID(),readTransform(b)));return List.copyOf(entries);}
    public static void register(){
        PayloadTypeRegistry.playC2S().register(Request.TYPE,Request.CODEC);PayloadTypeRegistry.playC2S().register(BatchRequest.TYPE,BatchRequest.CODEC);PayloadTypeRegistry.playC2S().register(PlaceRequest.TYPE,PlaceRequest.CODEC);
        PayloadTypeRegistry.playS2C().register(Reply.TYPE,Reply.CODEC);PayloadTypeRegistry.playS2C().register(BatchReply.TYPE,BatchReply.CODEC);PayloadTypeRegistry.playS2C().register(ScenePropsReply.TYPE,ScenePropsReply.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Request.TYPE,(r,c)->{
            var p=c.player();String error=switch(r.action){case BEGIN->FreezeService.begin(p);case END->{FreezeService.end(p.getUUID());yield "";}case FREEZE->FreezeService.acquire(p,r.actor);case RELEASE->{FreezeService.release(p,r.actor);yield "";}case MOVE->FreezeService.move(p,r.actor,r.transform);case REMOVE->FreezeService.removePlaced(p,r.actor);default->"Unknown studio request.";};
            var t=FreezeService.transform(p,r.actor);ServerPlayNetworking.send(p,new Reply(r.action,r.actor,t==null?r.transform:t,error));
            if(r.action==FREEZE||r.action==RELEASE||r.action==REMOVE)syncProps(p);
        });
        ServerPlayNetworking.registerGlobalReceiver(BatchRequest.TYPE,(r,c)->{
            var p=c.player();String error=r.enter?FreezeService.enter(p,r.actors):FreezeService.moveBatch(p,r.actors);var authoritative=new ArrayList<Entry>();
            if(error.isEmpty())for(var e:r.actors)authoritative.add(new Entry(e.actor,FreezeService.transform(p,e.actor)));
            ServerPlayNetworking.send(p,new BatchReply(r.enter,authoritative,error));if(r.enter&&error.isEmpty())syncProps(p);
        });
        ServerPlayNetworking.registerGlobalReceiver(PlaceRequest.TYPE,(r,c)->{var p=c.player();var result=FreezeService.place(p,r.source,r.transform);ServerPlayNetworking.send(p,new Reply(PLACE,result.actor(),r.transform,result.error()));syncProps(p);});
    }
    private static void syncProps(ServerPlayer p){ServerPlayNetworking.send(p,new ScenePropsReply(FreezeService.placedEntries(p)));}
    public static void send(int action,UUID actor,ActorTransform t){net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new Request(action,actor,t));}
    public static void batch(boolean enter,List<Entry> actors){net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new BatchRequest(enter,List.copyOf(actors)));}
    public static void place(Identifier type,ActorTransform transform){place(PlacementSpec.entity(type),transform);}
    public static void place(PlacementSpec source,ActorTransform transform){net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new PlaceRequest(source,transform));}
}

package com.example.upgradedwolves.network.message;

import com.example.upgradedwolves.client.ClientMessageHandler;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.fml.loading.FMLLoader;

public class RenderMessage implements IMessage<RenderMessage> {
    public int wolfId;
    public int wolfValue;
    public int wolfFur;
    //true render Wolf color; false render wolf leash
    public boolean renderType;

    public RenderMessage(){
        wolfId = 0;
        wolfValue = 0;
        wolfFur = 0;
    }

    public RenderMessage(int id,int value,int fur){
        wolfId = id;
        wolfValue = value;
        wolfFur = fur;
        renderType = true;
    }

    public RenderMessage(int id, int value,int fur, boolean type){
        wolfId = id;
        wolfValue = value;
        wolfFur = fur;
        renderType = type;
    }

    @Override
    public RenderMessage encode(RenderMessage message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.wolfId);
        buffer.writeInt(message.wolfValue);
        buffer.writeInt(message.wolfFur);
        buffer.writeBoolean(message.renderType);
        return message;
    }

    @Override
    public RenderMessage decode(FriendlyByteBuf buffer) {
        
        return new RenderMessage(buffer.readInt(),buffer.readInt(),buffer.readInt(),buffer.readBoolean());
    }

    @Override
    public RenderMessage handle(RenderMessage message, CustomPayloadEvent.Context context) {
        context.enqueueWork(() -> {
            // Client logic lives in ClientMessageHandler so this class stays loadable
            // on the server (the encoder needs it) without tripping the dist cleaner.
            if (FMLLoader.getDist() == Dist.CLIENT) {
                ClientMessageHandler.handle(message);
            }
        });
        context.setPacketHandled(true);
        return message;
    }
    
}
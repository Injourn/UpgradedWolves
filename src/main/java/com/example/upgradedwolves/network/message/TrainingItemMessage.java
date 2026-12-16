package com.example.upgradedwolves.network.message;

import com.example.upgradedwolves.client.ClientMessageHandler;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.event.network.CustomPayloadEvent;

public class TrainingItemMessage implements IMessage<TrainingItemMessage> {
    public int wolfValue;
    public int playerId;
    public TrainingItemMessage(){
        wolfValue = 0;
        playerId = 0;
    }
    public TrainingItemMessage(int val,int id){
        wolfValue = val;
        playerId = id;
    }
    @Override
    public TrainingItemMessage encode(TrainingItemMessage message, FriendlyByteBuf buffer) {                
        
        buffer.writeInt(message.wolfValue);        
        buffer.writeInt(message.playerId);
        return message;
    }

    @Override
    public TrainingItemMessage decode(FriendlyByteBuf buffer) {    
        return new TrainingItemMessage(buffer.readInt(),buffer.readInt());
    }

    @Override
    public TrainingItemMessage handle(TrainingItemMessage message, CustomPayloadEvent.Context context) {
        context.enqueueWork(() -> {
            // Client-side only (FG7 no longer supports @OnlyIn on mod classes); this
            // packet is only ever sent to players, but guard anyway. The client logic
            // lives in ClientMessageHandler so this class can be loaded on the server
            // (the encoder needs it) without tripping the dist cleaner.
            if (FMLLoader.getDist() == Dist.CLIENT) {
                ClientMessageHandler.handle(message);
            }
        });
        context.setPacketHandled(true);
        return message;
    }

}
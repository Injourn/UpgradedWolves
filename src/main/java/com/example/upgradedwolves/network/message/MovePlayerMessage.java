package com.example.upgradedwolves.network.message;

import java.util.UUID;

import com.example.upgradedwolves.client.ClientMessageHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.fml.loading.FMLLoader;

public class MovePlayerMessage implements IMessage<MovePlayerMessage> {
    public UUID playerId;
    public double d0;
    public double d1;
    public double d2;

    public MovePlayerMessage(){
        this.playerId = UUID.randomUUID();
        this.d0 = 0;
        this.d1 = 0;
        this.d2 = 0;
    }

    public MovePlayerMessage(UUID playerId, double d0, double d1, double d2){
        this.playerId = playerId;
        this.d0 = d0;
        this.d1 = d1;
        this.d2 = d2;
    }

    @Override
    public MovePlayerMessage encode(MovePlayerMessage message, FriendlyByteBuf buffer) {
        buffer.writeUUID(message.playerId);
        buffer.writeDouble(message.d0);
        buffer.writeDouble(message.d1);
        buffer.writeDouble(message.d2);
        return message;   
    }

    @Override
    public MovePlayerMessage decode(FriendlyByteBuf buffer) {
        
        return new MovePlayerMessage(buffer.readUUID(), buffer.readDouble(),buffer.readDouble(),buffer.readDouble());
    }

    @Override
    public MovePlayerMessage handle(MovePlayerMessage message, CustomPayloadEvent.Context context) {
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

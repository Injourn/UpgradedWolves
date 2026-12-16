package com.example.upgradedwolves.network.message;

import com.example.upgradedwolves.client.ClientMessageHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.fml.loading.FMLLoader;

public class SpawnLevelUpParticle implements IMessage<SpawnLevelUpParticle> {
    public int wolfId;
    public int statId;

    public SpawnLevelUpParticle(){
        wolfId = 0;
        statId = 0;
    }

    public SpawnLevelUpParticle(int wolf, int stat) {
        wolfId = wolf;
        statId = stat;
    }

    @Override
    public SpawnLevelUpParticle encode(SpawnLevelUpParticle message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.wolfId);
        buffer.writeInt(message.statId);
        return message;
    }

    @Override
    public SpawnLevelUpParticle decode(FriendlyByteBuf buffer) {
        
        return new SpawnLevelUpParticle(buffer.readInt(),buffer.readInt());
    }

    @Override
    public SpawnLevelUpParticle handle(SpawnLevelUpParticle message, CustomPayloadEvent.Context context) {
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

package com.example.upgradedwolves.network.message;

import com.example.upgradedwolves.client.ClientMessageHandler;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.fml.loading.FMLLoader;

public class CreateParticleForMobMessage implements IMessage<CreateParticleForMobMessage> {
    public int entityId;
    public ParticleOptions particleData;
    public int count;

    public CreateParticleForMobMessage(){
        entityId = 0;
        count = 0;
    }

    public CreateParticleForMobMessage(int entityId,ParticleOptions particleType,int count){
        this.entityId = entityId;
        this.particleData = particleType;
        this.count = count;
    }

    @Override
    public CreateParticleForMobMessage encode(CreateParticleForMobMessage message, FriendlyByteBuf buffer) {     
        EntityDataSerializers.PARTICLE.codec().encode((RegistryFriendlyByteBuf) buffer, message.particleData);
        buffer.writeInt(message.entityId);
        buffer.writeInt(message.count);
        return message;
    }

    @Override
    public CreateParticleForMobMessage decode(FriendlyByteBuf buffer) {
        
        ParticleOptions particleData = EntityDataSerializers.PARTICLE.codec().decode((RegistryFriendlyByteBuf) buffer);
        int entityId = buffer.readInt();
        int count = buffer.readInt();        
        return new CreateParticleForMobMessage(entityId,particleData,count);
    }

    @Override
    public CreateParticleForMobMessage handle(CreateParticleForMobMessage message, CustomPayloadEvent.Context context) {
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
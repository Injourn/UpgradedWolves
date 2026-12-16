package com.example.upgradedwolves.network.message;

import com.example.upgradedwolves.client.ClientMessageHandler;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraftforge.fml.loading.FMLLoader;

public class SyncWolfHandMessage implements IMessage<SyncWolfHandMessage> {    
    public int wolfId;
    public ItemStack item;

    public SyncWolfHandMessage(){
        this.wolfId = 0;
        this.item = null;
    }

    public SyncWolfHandMessage(int wolfId,ItemStack item){
        this.wolfId = wolfId;
        this.item = item;
    }

    @Override
    public SyncWolfHandMessage encode(SyncWolfHandMessage message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.wolfId);
        EntityDataSerializers.ITEM_STACK.codec().encode((RegistryFriendlyByteBuf) buffer, message.item);
        return message;
    }

    @Override
    public SyncWolfHandMessage decode(FriendlyByteBuf buffer) {
        int id = buffer.readInt();
        ItemStack item = EntityDataSerializers.ITEM_STACK.codec().decode((RegistryFriendlyByteBuf) buffer);
        return new SyncWolfHandMessage(id,item);
    }

    @Override
    public SyncWolfHandMessage handle(SyncWolfHandMessage message, CustomPayloadEvent.Context context) {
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

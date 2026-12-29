package com.exemplo.ravenboss;

import com.exemplo.ravenboss.client.Cena;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class Rede {
    public static final int ENTRADA = 1, MORTE = 2;
    private static final SimpleChannel CANAL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(RavenMod.MODID, "main"), () -> "1", "1"::equals, "1"::equals);

    public record Pacote(int tipo, int boss) {}

    static void registrar() {
        CANAL.registerMessage(0, Pacote.class, (m, b) -> {
            b.writeVarInt(m.tipo);
            b.writeInt(m.boss);
        }, b -> new Pacote(b.readVarInt(), b.readInt()), (m, c) -> {
            c.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> Cena.comecar(m.tipo, m.boss)));
            c.get().setPacketHandled(true);
        });
    }

    static void cena(ServerPlayer jogador, int tipo, int boss) {
        CANAL.send(PacketDistributor.PLAYER.with(() -> jogador), new Pacote(tipo, boss));
    }
}

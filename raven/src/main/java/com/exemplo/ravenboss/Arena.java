package com.exemplo.ravenboss;

import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** A única arena do mundo: construção, proteção, porta e andamento da luta. */
public class Arena extends SavedData {
    private static final int SEM_ARENA = 0, PRONTA = 1, LUTA = 2, VENCIDA = 3;
    private static final int DURACAO_ENTRADA = 160;

    private int x, y, z, estado;
    private boolean sorteada;
    private UUID boss;
    // só valem durante a luta; ao reabrir o mundo a luta recomeça
    private final Set<UUID> lutadores = new HashSet<>();
    private int tempoLuta;

    public static Arena obter(MinecraftServer servidor) {
        ServerLevel mundo = servidor.overworld();
        Arena a = mundo.getDataStorage().computeIfAbsent(Arena::carregar, Arena::new, "ravenboss_arena");
        if (!a.sorteada) a.sortear(mundo);
        return a;
    }

    private void sortear(ServerLevel mundo) {
        BlockPos spawn = mundo.getSharedSpawnPos();
        var fonte = mundo.getChunkSource();
        for (int tentativa = 0; tentativa < 60; tentativa++) {
            double angulo = mundo.random.nextDouble() * Math.PI * 2;
            int d = 600 + mundo.random.nextInt(900);
            x = spawn.getX() + (int) (Math.cos(angulo) * d);
            z = spawn.getZ() + (int) (Math.sin(angulo) * d);
            if (fonte.getGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, mundo, fonte.randomState())
                    > fonte.getGenerator().getSeaLevel()) break;
        }
        sorteada = true;
        setDirty();
    }

    private static Arena carregar(CompoundTag tag) {
        Arena a = new Arena();
        a.x = tag.getInt("x");
        a.y = tag.getInt("y");
        a.z = tag.getInt("z");
        a.estado = tag.getInt("estado") == LUTA ? PRONTA : tag.getInt("estado");
        if (tag.hasUUID("boss")) a.boss = tag.getUUID("boss");
        a.sorteada = true;
        return a;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("x", x);
        tag.putInt("y", y);
        tag.putInt("z", z);
        tag.putInt("estado", estado);
        if (boss != null) tag.putUUID("boss", boss);
        return tag;
    }

    /** Interior de 40x40: de -20 a +20 em torno do centro. */
    private boolean dentro(double px, double py, double pz, double folga) {
        return px >= x - 20 + folga && px <= x + 20 - folga && pz >= z - 20 + folga && pz <= z + 20 - folga
                && py >= y - 2 && py <= y + 14;
    }

    private boolean protegido(LevelAccessor mundo, BlockPos p) {
        return estado != SEM_ARENA && mundo instanceof ServerLevel m && m.dimension() == Level.OVERWORLD
                && p.getX() >= x - 21 && p.getX() <= x + 20 && p.getZ() >= z - 21 && p.getZ() <= z + 20
                && p.getY() >= y - 4 && p.getY() <= y + 14;
    }

    private void bloco(ServerLevel m, int px, int py, int pz, BlockState b) {
        m.setBlock(new BlockPos(px, py, pz), b, Block.UPDATE_CLIENTS);
    }

    private void construir(ServerLevel m) {
        int soma = 0, n = 0;
        for (int dx = -16; dx <= 16; dx += 8) {
            for (int dz = -16; dz <= 16; dz += 8) {
                soma += m.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + dx, z + dz) - 1;
                n++;
            }
        }
        y = Math.max(soma / n, m.getSeaLevel());
        BlockState ar = Blocks.AIR.defaultBlockState();
        BlockState muro = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        for (int dx = -21; dx <= 20; dx++) {
            for (int dz = -21; dz <= 20; dz++) {
                boolean parede = dx == -21 || dx == 20 || dz == -21 || dz == 20;
                for (int h = -4; h < 0; h++) bloco(m, x + dx, y + h, z + dz, Blocks.DEEPSLATE.defaultBlockState());
                boolean trilha = Math.abs(dx) <= 2 || Math.abs(Math.hypot(dx, dz) - 11) < 0.7;
                bloco(m, x + dx, y, z + dz, (trilha ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.DEEPSLATE_TILES)
                        .defaultBlockState());
                for (int h = 1; h <= 18; h++) {
                    boolean porta = dz == 20 && Math.abs(dx) <= 2 && h <= 5;
                    boolean ameia = h == 11 && Math.floorMod(dx + dz, 3) == 0;
                    bloco(m, x + dx, y + h, z + dz, parede && !porta && (h <= 10 || ameia) ? muro : ar);
                }
            }
        }
        for (int dx : new int[]{-15, 14}) {
            for (int dz : new int[]{-15, -5, 5, 14}) {
                for (int h = 1; h <= 4; h++) {
                    bloco(m, x + dx, y + h, z + dz, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
                }
                bloco(m, x + dx, y + 5, z + dz, Blocks.SOUL_LANTERN.defaultBlockState());
            }
        }
        for (int dx = -3; dx <= 3; dx += 6) bloco(m, x + dx, y + 6, z + 20, Blocks.CRYING_OBSIDIAN.defaultBlockState());
        estado = PRONTA;
        setDirty();
    }

    private void porta(ServerLevel m, boolean fechada) {
        BlockState b = (fechada ? Blocks.CRYING_OBSIDIAN : Blocks.AIR).defaultBlockState();
        for (int dx = -2; dx <= 2; dx++) {
            for (int h = 1; h <= 5; h++) m.setBlock(new BlockPos(x + dx, y + h, z + 20), b, Block.UPDATE_ALL);
        }
    }

    private RavenBoss criarBoss(ServerLevel m) {
        // nunca duplicar: se já existe uma boss da arena, reaproveita ela
        RavenBoss existente = acharBoss(m);
        if (existente != null) return existente;
        RavenBoss novo = RavenMod.RAVEN.get().create(m);
        if (novo == null) return null;
        novo.moveTo(x, y + 1, z - 12, 0, 0);
        novo.daArena = true;
        novo.dormir();
        m.addFreshEntity(novo);
        boss = novo.getUUID();
        setDirty();
        return novo;
    }

    /** Acha a boss da arena e remove qualquer duplicada que tenha sobrado. */
    private RavenBoss acharBoss(ServerLevel m) {
        RavenBoss escolhida = null;
        for (RavenBoss r : m.getEntitiesOfClass(RavenBoss.class,
                new net.minecraft.world.phys.AABB(x - 80, y - 20, z - 80, x + 80, y + 80, z + 80))) {
            if (!r.daArena || !r.isAlive()) continue;
            if (escolhida == null || r.getUUID().equals(boss)) {
                if (escolhida != null && escolhida != r) escolhida.discard();
                escolhida = r;
            } else {
                r.discard();
            }
        }
        if (escolhida != null && !escolhida.getUUID().equals(boss)) {
            boss = escolhida.getUUID();
            setDirty();
        }
        return escolhida;
    }

    private void atualizar(MinecraftServer servidor) {
        if (estado == VENCIDA) return;
        ServerLevel m = servidor.overworld();
        List<ServerPlayer> perto = new ArrayList<>(m.getPlayers(p -> Math.hypot(p.getX() - x, p.getZ() - z) < 96));
        if (estado == SEM_ARENA) {
            boolean carregado = m.hasChunkAt(new BlockPos(x - 24, 64, z - 24)) && m.hasChunkAt(new BlockPos(x + 24, 64, z + 24))
                    && m.hasChunkAt(new BlockPos(x - 24, 64, z + 24)) && m.hasChunkAt(new BlockPos(x + 24, 64, z - 24));
            if (!perto.isEmpty() && carregado) {
                construir(m);
                criarBoss(m);
            }
            return;
        }
        if (perto.isEmpty() && estado == PRONTA) return;
        RavenBoss chefe = acharBoss(m);
        boolean pacifico = m.getDifficulty() == Difficulty.PEACEFUL;
        List<ServerPlayer> entrando = m.getPlayers(p -> p.isAlive() && !p.isCreative() && !p.isSpectator()
                && dentro(p.getX(), p.getY(), p.getZ(), 1.5));

        if (estado == PRONTA) {
            if (entrando.isEmpty() || pacifico) return;
            if (chefe == null) chefe = criarBoss(m);
            if (chefe == null) return;
            estado = LUTA;
            tempoLuta = 0;
            lutadores.clear();
            porta(m, true);
            chefe.preparar();
            int i = 0;
            for (ServerPlayer p : entrando) {
                lutadores.add(p.getUUID());
                p.stopRiding();
                p.teleportTo(m, x + 0.5 + (i++ % 5) * 1.5 - 1.5 * Math.min(i - 1, 1), y + 1, z + 16.5, 180, 0);
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, DURACAO_ENTRADA + 20, 4, false, false));
                Rede.cena(p, Rede.ENTRADA, chefe.getId());
            }
            return;
        }

        // LUTA multiplayer: quem entrar na arena no meio da batalha vira lutador
        // na hora, sem cutscene de novo. Quem morreu ou saiu do jogo sai da lista.
        // Criativo/espectador dentro da arena NÃO encerra a luta nem reseta a boss.
        tempoLuta++;
        for (ServerPlayer p : entrando) lutadores.add(p.getUUID());
        lutadores.removeIf(id -> {
            ServerPlayer p = servidor.getPlayerList().getPlayer(id);
            return p == null || !p.isAlive();
        });
        // presença com folga enorme: 60 blocos na horizontal e 60 de altura,
        // para voar no criativo ou se afastar testando não resetar a luta
        boolean alguemNaArena = !m.getPlayers(p -> p.isAlive()
                && Math.hypot(p.getX() - x, p.getZ() - z) < 60
                && p.getY() >= y - 10 && p.getY() <= y + 60).isEmpty();
        for (UUID id : lutadores) {
            ServerPlayer p = servidor.getPlayerList().getPlayer(id);
            if (p != null && (p.level() != m || !dentro(p.getX(), p.getY(), p.getZ(), -0.6))) {
                p.teleportTo(m, x + 0.5, y + 1, z + 10.5, 180, 0);
            }
        }
        if (!alguemNaArena || pacifico || chefe == null && tempoLuta > 40) {
            estado = PRONTA;
            porta(m, false);
            if (chefe != null && chefe.isAlive()) {
                chefe.setHealth(chefe.getMaxHealth());
                chefe.setTarget(null);
                chefe.teleportTo(x, y + 1, z - 12);
                chefe.dormir();
            }
            return;
        }
        if (chefe != null && !dentro(chefe.getX(), chefe.getY(), chefe.getZ(), 0.5)) chefe.teleportTo(x, y + 1, z);
    }

    /** Chamado quando a chefe da arena morre: a porta só abre depois da cena. */
    static void vencer(MinecraftServer servidor) {
        Arena a = obter(servidor);
        a.estado = VENCIDA;
        a.lutadores.clear();
        a.porta(servidor.overworld(), false);
        a.setDirty();
    }

    @Mod.EventBusSubscriber(modid = RavenMod.MODID)
    public static final class Eventos {
        @SubscribeEvent
        public static void tick(TickEvent.ServerTickEvent event) {
            if (event.phase == TickEvent.Phase.END) obter(event.getServer()).atualizar(event.getServer());
        }

        @SubscribeEvent
        public static void quebrar(BlockEvent.BreakEvent event) {
            if (!(event.getPlayer() instanceof ServerPlayer p) || p.isCreative()) return;
            if (obter(p.server).protegido(event.getLevel(), event.getPos())) event.setCanceled(true);
        }

        @SubscribeEvent
        public static void colocar(BlockEvent.EntityPlaceEvent event) {
            if (event.getEntity() instanceof ServerPlayer p && !p.isCreative()
                    && obter(p.server).protegido(event.getLevel(), event.getPos())) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void balde(FillBucketEvent event) {
            if (event.getEntity() instanceof ServerPlayer p && !p.isCreative()
                    && obter(p.server).protegido(p.level(), p.blockPosition())) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void explosao(ExplosionEvent.Detonate event) {
            if (event.getLevel() instanceof ServerLevel m) {
                Arena a = obter(m.getServer());
                event.getAffectedBlocks().removeIf(p -> a.protegido(m, p));
            }
        }

        @SubscribeEvent
        public static void nascer(MobSpawnEvent.FinalizeSpawn event) {
            ServerLevel m = event.getLevel().getLevel();
            if (event.getSpawnType() == MobSpawnType.NATURAL
                    && obter(m.getServer()).protegido(m, BlockPos.containing(event.getX(), event.getY(), event.getZ()))) {
                event.setSpawnCancelled(true);
            }
        }

        /** Junta o "bossraven" ao comando /locate que já existe. */
        @SubscribeEvent
        public static void comandos(RegisterCommandsEvent event) {
            event.getDispatcher().register(Commands.literal("locate").then(Commands.literal("bossraven")
                    .executes(ctx -> {
                        Arena a = obter(ctx.getSource().getServer());
                        String fim = a.estado == VENCIDA ? " (a chefe já foi derrotada)" : "";
                        ctx.getSource().sendSuccess(() -> Component.literal(
                                "Arena da Raven: X " + a.x + ", Z " + a.z + " (entrada pelo sul)" + fim), false);
                        return 1;
                    })));
        }
    }
}

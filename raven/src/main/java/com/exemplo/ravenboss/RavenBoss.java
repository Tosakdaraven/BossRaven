package com.exemplo.ravenboss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

public class RavenBoss extends Monster {
    public static final float VIDA_TOTAL = 3000;
    /** O jogo limita a vida máxima a 1024; o dano recebido é reduzido na mesma proporção. */
    private static final float VIDA_DO_JOGO = 1024;
    private static final EntityDataAccessor<Integer> GOLPE =
            SynchedEntityData.defineId(RavenBoss.class, EntityDataSerializers.INT);

    /** Ticks desde o começo do golpe atual, dos dois lados. */
    public int tempo;
    private int espera = 40, anterior;
    private boolean faseDois;
    /** true só para a chefe única da arena. */
    boolean daArena;
    private final Set<Integer> atingidos = new HashSet<>();
    private final ServerBossEvent barra = new ServerBossEvent(Component.translatable("entity.ravenboss.raven_boss"),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);

    public RavenBoss(EntityType<? extends RavenBoss> tipo, Level mundo) {
        super(tipo, mundo);
        this.xpReward = 500;
        this.setMaxUpStep(1.5F);
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, VIDA_DO_JOGO)
                .add(Attributes.ARMOR, 8)
                .add(Attributes.MOVEMENT_SPEED, 0.21)
                .add(Attributes.FOLLOW_RANGE, 48)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    public int golpe() {
        return entityData.get(GOLPE);
    }

    void dormir() {
        comecar(Golpes.DORMINDO);
        faseDois = false;
        barra.setVisible(false);
        barra.setColor(BossEvent.BossBarColor.PURPLE);
        yBodyRot = yHeadRot = getYRot();
    }

    void preparar() {
        comecar(Golpes.PREPARAR);
        setYRot(0);
        yBodyRot = yHeadRot = 0;
    }

    private void comecar(int golpe) {
        entityData.set(GOLPE, golpe);
        tempo = 0;
        atingidos.clear();
        getNavigation().stop();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> chave) {
        super.onSyncedDataUpdated(chave);
        if (level().isClientSide && GOLPE.equals(chave)) tempo = 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (golpe() != Golpes.NADA) tempo++;
        if (level().isClientSide && faseDois()) {
            level().addParticle(ParticleTypes.REVERSE_PORTAL, getRandomX(0.8), getRandomY(), getRandomZ(0.8), 0, 0.05, 0);
        }
    }

    public boolean faseDois() {
        return getHealth() < getMaxHealth() / 2;
    }

    @Override
    protected void customServerAiStep() {
        barra.setProgress(getHealth() / getMaxHealth());
        if (golpe() == Golpes.DORMINDO) return;
        if (golpe() == Golpes.PREPARAR) {
            if (tempo == 68) som(SoundEvents.WARDEN_HEARTBEAT, 4, 0.6F);
            if (tempo == 128) {
                pancada(position().add(frente().scale(4)), 3);
                som(SoundEvents.ENDER_DRAGON_GROWL, 3, 0.6F);
            }
            if (tempo >= Golpes.DURACAO[Golpes.PREPARAR]) {
                barra.setVisible(true);
                comecar(Golpes.NADA);
                espera = 20;
            }
            return;
        }
        LivingEntity alvo = getTarget();
        // multiplayer: se o alvo morreu, saiu ou entrou no criativo, a boss
        // passa para o próximo lutador em sobrevivência, sem resetar a luta
        if (alvo instanceof Player jogador && (jogador.isCreative() || jogador.isSpectator())
                || alvo != null && !alvo.isAlive()) {
            setTarget(null);
            alvo = null;
        }
        if (alvo == null && level() instanceof ServerLevel mundo) {
            Player proximo = null;
            for (ServerPlayer jogador : mundo.getPlayers(p -> p.isAlive()
                    && !p.isCreative() && !p.isSpectator() && p.distanceTo(this) < 48)) {
                if (proximo == null || jogador.distanceTo(this) < proximo.distanceTo(this)) {
                    proximo = jogador;
                }
            }
            if (proximo != null) {
                setTarget(proximo);
                alvo = proximo;
            }
        }
        if (faseDois() && !faseDois && golpe() == Golpes.NADA) {
            faseDois = true;
            barra.setColor(BossEvent.BossBarColor.RED);
            comecar(Golpes.RUGIDO);
            som(SoundEvents.ENDER_DRAGON_GROWL, 3, 0.7F);
        }
        if (golpe() != Golpes.NADA) {
            executar(alvo);
            if (tempo >= Golpes.DURACAO[golpe()]) {
                anterior = golpe();
                comecar(Golpes.NADA);
                espera = faseDois ? 10 + random.nextInt(18) : 24 + random.nextInt(30);
            }
            return;
        }
        if (alvo == null || !alvo.isAlive()) return;
        getLookControl().setLookAt(alvo, 10, 30);
        double distancia = distanceTo(alvo);
        if (distancia > 3.5) {
            if (tickCount % 10 == 0) getNavigation().moveTo(alvo, faseDois ? 1.25 : 1.0);
        } else {
            getNavigation().stop();
            encarar(alvo, 6);
        }
        if (--espera > 0) return;
        int escolhido = escolher(distancia);
        if (escolhido != Golpes.NADA) {
            comecar(escolhido);
            som(SoundEvents.WARDEN_ATTACK_IMPACT, 1.5F, 0.5F);
        }
    }

    /** Escolhe conforme a distância, sem repetir o golpe anterior. */
    private int escolher(double distancia) {
        int[] opcoes;
        if (distancia < 6) {
            opcoes = faseDois ? new int[]{Golpes.CUTELO, Golpes.VARRIDA, Golpes.COMBO, Golpes.NOVA}
                    : new int[]{Golpes.CUTELO, Golpes.VARRIDA, Golpes.COMBO};
        } else if (distancia < 18) {
            opcoes = new int[]{Golpes.SALTO, Golpes.ESTOCADA};
        } else {
            return Golpes.NADA;
        }
        int golpe = opcoes[random.nextInt(opcoes.length)];
        return golpe == anterior ? opcoes[random.nextInt(opcoes.length)] : golpe;
    }

    private void executar(LivingEntity alvo) {
        int golpe = golpe();
        getNavigation().stop();
        // acompanha o alvo só na preparação; depois o golpe é comprometido e dá para desviar
        boolean mirando = switch (golpe) {
            case Golpes.CUTELO -> tempo < 32;
            case Golpes.VARRIDA -> tempo < 22;
            case Golpes.COMBO -> tempo < 18 || tempo > 28 && tempo < 38 || tempo > 48 && tempo < 70;
            case Golpes.SALTO, Golpes.ESTOCADA -> tempo < 22;
            default -> false;
        };
        if (mirando && alvo != null) encarar(alvo, 12);

        if (golpe == Golpes.COMBO && (tempo == 20 || tempo == 40)) avancar(0.45);
        if (golpe == Golpes.SALTO && tempo == 22 && alvo != null) {
            Vec3 ate = alvo.position().subtract(position());
            double h = Math.min(18, ate.horizontalDistance());
            Vec3 rumo = new Vec3(ate.x, 0, ate.z).normalize().scale(Math.max(0, h - 2) / 17);
            setDeltaMovement(rumo.x, 0.85, rumo.z);
            hasImpulse = true;
        }
        if (golpe == Golpes.ESTOCADA && tempo >= 27 && tempo <= 36) {
            avancar(1.1);
            atingir(position().add(frente().scale(2.5)), 2.8, 180, 16, 1.2);
        }
        if (golpe == Golpes.ESTOCADA && tempo == 26) som(SoundEvents.PLAYER_ATTACK_SWEEP, 3, 0.5F);
        if (golpe == Golpes.RUGIDO && tempo > 22 && tempo % 6 == 0) onda(position(), 3 + (tempo - 22) * 0.25);

        if (!Golpes.impacto(golpe, tempo)) return;
        atingidos.clear();
        switch (golpe) {
            case Golpes.CUTELO -> {
                Vec3 ponto = position().add(frente().scale(4));
                atingir(position(), 6.5, 40, 22, 1.0);
                atingir(ponto, 3, 180, 12, 1.0);
                pancada(ponto, 2.5);
            }
            case Golpes.VARRIDA -> {
                atingir(position(), 6.5, 110, 16, 1.6);
                cortar(5);
            }
            case Golpes.COMBO -> {
                if (tempo < 76) {
                    atingir(position(), 6, 90, 11, 0.7);
                    cortar(4.5);
                } else {
                    Vec3 ponto = position().add(frente().scale(4));
                    atingir(ponto, 3.5, 180, 20, 1.2);
                    pancada(ponto, 3);
                }
            }
            case Golpes.SALTO -> {
                atingir(position(), 6, 180, 22, 1.4);
                pancada(position().add(frente().scale(2)), 4.5);
            }
            case Golpes.NOVA -> {
                double raio = 4 + (tempo - 50) * 0.5;
                atingir(position(), raio, 180, 15, 1.0);
                pancada(position(), 2);
                onda(position(), raio);
            }
            default -> {
            }
        }
    }

    private Vec3 frente() {
        return Vec3.directionFromRotation(0, yBodyRot);
    }

    private void encarar(LivingEntity alvo, float maximo) {
        float quero = (float) (Mth.atan2(alvo.getZ() - getZ(), alvo.getX() - getX()) * Mth.RAD_TO_DEG) - 90;
        float novo = Mth.approachDegrees(getYRot(), quero, maximo);
        setYRot(novo);
        yBodyRot = novo;
        yHeadRot = novo;
    }

    private void avancar(double forca) {
        Vec3 f = frente().scale(forca);
        setDeltaMovement(f.x, getDeltaMovement().y, f.z);
    }

    /** Fere quem estiver no raio e dentro do ângulo à frente; cada alvo só uma vez por pancada. */
    private void atingir(Vec3 centro, double raio, double meioAngulo, float dano, double empurrao) {
        for (LivingEntity vivo : level().getEntitiesOfClass(LivingEntity.class,
                getBoundingBox().inflate(raio + 8), e -> e != this && e.isAlive())) {
            Vec3 ate = vivo.position().subtract(centro);
            if (ate.horizontalDistance() > raio || Math.abs(ate.y) > 3.5) continue;
            Vec3 plano = new Vec3(ate.x, 0, ate.z).normalize();
            if (meioAngulo < 180 && plano.dot(frente()) < Math.cos(Math.toRadians(meioAngulo))) continue;
            if (!atingidos.add(vivo.getId())) continue;
            if (vivo.hurt(damageSources().mobAttack(this), dano)) {
                vivo.knockback(empurrao, -plano.x, -plano.z);
                vivo.hurtMarked = true;
            }
        }
    }

    private void cortar(double alcance) {
        ServerLevel mundo = (ServerLevel) level();
        for (int a = -90; a <= 90; a += 30) {
            Vec3 p = position().add(Vec3.directionFromRotation(0, yBodyRot + a).scale(alcance));
            mundo.sendParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y + 1.4, p.z, 1, 0, 0, 0, 0);
        }
        som(SoundEvents.PLAYER_ATTACK_SWEEP, 3, 0.5F);
    }

    /** Impacto no chão: lascas do bloco, poeira e som pesado, sem destruir nada. */
    private void pancada(Vec3 p, double raio) {
        ServerLevel mundo = (ServerLevel) level();
        BlockState chao = mundo.getBlockState(BlockPos.containing(p.x, p.y - 0.5, p.z));
        if (!chao.isAir()) {
            mundo.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, chao), p.x, p.y + 0.2, p.z, 120,
                    raio / 2, 0.3, raio / 2, 0.3);
        }
        mundo.sendParticles(ParticleTypes.EXPLOSION, p.x, p.y + 0.5, p.z, 3, raio / 3, 0.2, raio / 3, 0);
        mundo.sendParticles(ParticleTypes.LARGE_SMOKE, p.x, p.y + 0.2, p.z, 40, raio / 2, 0.1, raio / 2, 0.05);
        som(SoundEvents.ANVIL_LAND, 1.5F, 0.5F);
        som(SoundEvents.GENERIC_EXPLODE, 1.5F, 0.7F);
    }

    private void onda(Vec3 c, double raio) {
        for (int i = 0; i < 48; i++) {
            double a = Math.PI * 2 * i / 48;
            ((ServerLevel) level()).sendParticles(ParticleTypes.DRAGON_BREATH, c.x + Math.cos(a) * raio, c.y + 0.2,
                    c.z + Math.sin(a) * raio, 2, 0.1, 0.2, 0.1, 0.01);
        }
    }

    private void som(SoundEvent som, float volume, float tom) {
        level().playSound(null, getX(), getY(), getZ(), som, getSoundSource(), volume, tom);
    }

    @Override
    public boolean hurt(DamageSource fonte, float dano) {
        // invulnerável na troca de fase, dormindo e durante a entrada (menos /kill)
        boolean intocavel = golpe() == Golpes.RUGIDO || golpe() == Golpes.DORMINDO || golpe() == Golpes.PREPARAR;
        if (intocavel && !fonte.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        return super.hurt(fonte, dano * VIDA_DO_JOGO / VIDA_TOTAL);
    }

    @Override
    public void die(DamageSource fonte) {
        boolean primeira = !dead;
        super.die(fonte);
        if (primeira && level() instanceof ServerLevel mundo) {
            comecar(Golpes.NADA);
            for (ServerPlayer jogador : mundo.getPlayers(p -> p.isAlive() && p.distanceTo(this) < 48)) {
                jogador.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 170, 4, false, false));
                Rede.cena(jogador, Rede.MORTE, getId());
            }
        }
    }

    /** Morte lenta: ajoelha e se desfaz. */
    @Override
    protected void tickDeath() {
        deathTime++;
        if (level() instanceof ServerLevel mundo) {
            barra.setProgress(0);
            mundo.sendParticles(ParticleTypes.PORTAL, getX(), getY() + 1.5, getZ(), 15, 0.5, 1, 0.5, 0.2);
            if (deathTime >= 150) {
                if (daArena) Arena.vencer(mundo.getServer()); // a porta abre quando a cena acaba
                mundo.sendParticles(ParticleTypes.DRAGON_BREATH, getX(), getY() + 1.5, getZ(), 200, 0.6, 1, 0.6, 0.1);
                remove(Entity.RemovalReason.KILLED);
            }
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer jogador) {
        super.startSeenByPlayer(jogador);
        barra.addPlayer(jogador);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer jogador) {
        super.stopSeenByPlayer(jogador);
        barra.removePlayer(jogador);
    }

    @Override
    public boolean removeWhenFarAway(double distancia) {
        return false;
    }

    @Override
    public boolean causeFallDamage(float altura, float fator, DamageSource fonte) {
        return false;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(GOLPE, Golpes.NADA);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("faseDois", faseDois);
        tag.putBoolean("daArena", daArena);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        faseDois = tag.getBoolean("faseDois");
        daArena = tag.getBoolean("daArena");
        if (daArena) dormir();
        if (faseDois) barra.setColor(BossEvent.BossBarColor.RED);
    }
}

package com.exemplo.ravenboss;

/**
 * Animações por quadros-chave. Cada golpe tem preparação lenta, pausa, pancada rápida e recuperação.
 * Cada quadro é {tick, canal, valor, canal, valor...}; canal omitido volta à pose de descanso.
 */
public final class Golpes {
    public static final int NADA = 0, CUTELO = 1, VARRIDA = 2, COMBO = 3, SALTO = 4, ESTOCADA = 5,
            RUGIDO = 6, NOVA = 7,
            PREPARAR = 8, DORMINDO = 9;
    /** Canais da pose. */
    public static final int ALTURA = 0, QUADRIL = 1, TRONCO_X = 2, TRONCO_Y = 3, TRONCO_Z = 4, CABECA = 5,
            BD_X = 6, BD_Y = 7, BD_Z = 8, AD_X = 9, ESPADA_X = 10, BE_X = 11, BE_Y = 12, BE_Z = 13, AE_X = 14,
            PD_X = 15, CD_X = 16, PE_X = 17, CE_X = 18, ESPADA_Y = 19, CANAIS = 20;
    public static final int[] DURACAO = {0, 72, 58, 100, 80, 64, 60, 90, 160, Integer.MAX_VALUE};

    private static final float[] DESCANSO = {0, 0, 0.06F, 0, 0, 0, -0.15F, 0, 0.22F, -0.25F, 0.45F,
            0.05F, 0, -0.18F, -0.2F, 0, 0, 0, 0, 0.25F};

    private static final float[][][] QUADROS = new float[10][][];

    static {
        QUADROS[CUTELO] = new float[][]{{0},
                // ergue devagar e segura no alto (golpe atrasado)
                {18, BD_X, -2.9F, AD_X, -0.2F, ESPADA_X, -0.3F, BE_X, -2.6F, BE_Y, -0.5F, TRONCO_X, -0.3F, PD_X, 0.4F, PE_X, -0.5F, CE_X, 0.3F},
                {33, BD_X, -3.05F, AD_X, -0.3F, ESPADA_X, -0.4F, BE_X, -2.75F, BE_Y, -0.5F, TRONCO_X, -0.4F, PD_X, 0.4F, PE_X, -0.5F, CE_X, 0.3F},
                {38, BD_X, -0.7F, AD_X, 0, ESPADA_X, 1.0F, BE_X, -0.9F, BE_Y, -0.5F, TRONCO_X, 0.75F, ALTURA, 3, PD_X, -1.0F, CD_X, 1.2F, PE_X, 0.3F, CE_X, 0.8F},
                {56, BD_X, -0.65F, AD_X, 0, ESPADA_X, 1.0F, BE_X, -0.8F, BE_Y, -0.5F, TRONCO_X, 0.8F, ALTURA, 3, PD_X, -1.0F, CD_X, 1.2F, PE_X, 0.3F, CE_X, 0.8F},
                {72}};
        QUADROS[VARRIDA] = new float[][]{{0},
                {20, BD_X, -1.5F, BD_Y, 1.9F, AD_X, 0, ESPADA_X, 1.5F, ESPADA_Y, 0, TRONCO_Y, 0.9F, QUADRIL, 0.3F, ALTURA, 1.5F, PD_X, 0.5F, PE_X, -0.5F},
                {25, BD_X, -1.5F, BD_Y, 2.0F, AD_X, 0, ESPADA_X, 1.5F, ESPADA_Y, 0, TRONCO_Y, 1.0F, QUADRIL, 0.35F, ALTURA, 2, PD_X, 0.5F, PE_X, -0.5F},
                {31, BD_X, -1.45F, BD_Y, -1.2F, AD_X, 0, ESPADA_X, 1.55F, ESPADA_Y, 0, TRONCO_Y, -1.0F, QUADRIL, -0.35F, ALTURA, 2, PD_X, -0.6F, PE_X, 0.4F},
                {44, BD_X, -1.2F, BD_Y, -1.4F, AD_X, 0, ESPADA_X, 1.5F, TRONCO_Y, -1.1F, QUADRIL, -0.4F, ALTURA, 2, PD_X, -0.6F, PE_X, 0.4F},
                {58}};
        QUADROS[COMBO] = new float[][]{{0},
                {18, BD_X, -2.3F, BD_Y, 1.0F, ESPADA_X, 0.3F, TRONCO_Y, 0.7F},
                {24, BD_X, -0.8F, BD_Y, -0.9F, ESPADA_X, 1.2F, TRONCO_Y, -0.7F, TRONCO_X, 0.35F, PD_X, -0.6F, CD_X, 0.6F},
                {38, BD_X, -1.6F, BD_Y, -1.5F, ESPADA_X, 1.5F, TRONCO_Y, -0.9F},
                {44, BD_X, -1.5F, BD_Y, 1.4F, ESPADA_X, 1.5F, TRONCO_Y, 0.9F, PE_X, -0.6F, CE_X, 0.6F},
                {56, BD_X, -2.9F, BE_X, -2.6F, BE_Y, -0.5F, ESPADA_X, -0.3F, TRONCO_X, -0.35F},
                {71, BD_X, -3.05F, BE_X, -2.7F, BE_Y, -0.5F, ESPADA_X, -0.4F, TRONCO_X, -0.45F, ALTURA, -1},
                {76, BD_X, -0.65F, BE_X, -0.8F, BE_Y, -0.5F, ESPADA_X, 1.0F, TRONCO_X, 0.8F, ALTURA, 3, PD_X, -1.0F, CD_X, 1.2F, CE_X, 0.8F},
                {90, BD_X, -0.65F, BE_X, -0.8F, BE_Y, -0.5F, ESPADA_X, 1.0F, TRONCO_X, 0.8F, ALTURA, 3, PD_X, -1.0F, CD_X, 1.2F, CE_X, 0.8F},
                {100}};
        QUADROS[SALTO] = new float[][]{{0},
                {20, ALTURA, 5, TRONCO_X, 0.7F, PD_X, -1.2F, CD_X, 1.7F, PE_X, -0.8F, CE_X, 1.7F, BD_X, -0.6F, ESPADA_X, 0.7F},
                {32, ALTURA, -2, TRONCO_X, -0.4F, BD_X, -3.0F, BE_X, -2.7F, BE_Y, -0.5F, ESPADA_X, -0.3F, PD_X, -0.9F, CD_X, 1.4F, PE_X, 0.3F, CE_X, 1.2F},
                {44, ALTURA, 5, TRONCO_X, 0.85F, BD_X, -0.6F, BE_X, -0.7F, BE_Y, -0.5F, ESPADA_X, 1.0F, PD_X, -1.3F, CD_X, 1.6F, PE_X, 0.2F, CE_X, 1.5F},
                {62, ALTURA, 5, TRONCO_X, 0.85F, BD_X, -0.6F, BE_X, -0.7F, BE_Y, -0.5F, ESPADA_X, 1.0F, PD_X, -1.3F, CD_X, 1.6F, PE_X, 0.2F, CE_X, 1.5F},
                {80}};
        QUADROS[ESTOCADA] = new float[][]{{0},
                {24, BD_X, 0.7F, AD_X, -1.6F, ESPADA_X, 0.9F, ESPADA_Y, 0, TRONCO_Y, 0.8F, TRONCO_X, 0.2F, ALTURA, 2.5F, PD_X, 0.6F, CD_X, 0.5F, PE_X, -0.8F, CE_X, 0.9F},
                {30, BD_X, -1.55F, AD_X, 0, ESPADA_X, 1.55F, ESPADA_Y, 0, TRONCO_Y, -0.4F, TRONCO_X, 0.5F, ALTURA, 2.5F, BE_X, 0.9F, PD_X, 0.8F, PE_X, -1.0F, CE_X, 0.9F},
                {48, BD_X, -1.55F, AD_X, 0, ESPADA_X, 1.55F, ESPADA_Y, 0, TRONCO_Y, -0.4F, TRONCO_X, 0.5F, ALTURA, 2.5F, BE_X, 0.9F, PD_X, 0.8F, PE_X, -1.0F, CE_X, 0.9F},
                {64}};
        QUADROS[RUGIDO] = new float[][]{{0},
                {14, TRONCO_X, 0.7F, CABECA, 0.5F, ALTURA, 3, BD_X, -0.6F, BE_X, -0.6F, PD_X, -0.6F, CD_X, 1.0F, CE_X, 1.0F},
                {24, TRONCO_X, -0.45F, CABECA, -0.7F, BD_X, -0.4F, BD_Z, 1.5F, BE_X, -0.4F, BE_Z, -1.5F},
                {48, TRONCO_X, -0.5F, CABECA, -0.8F, BD_X, -0.5F, BD_Z, 1.7F, BE_X, -0.5F, BE_Z, -1.7F},
                {60}};
        QUADROS[NOVA] = new float[][]{{0},
                // vira a espada para baixo, ergue e crava no chão
                {28, BD_X, -2.6F, BE_X, -2.6F, BD_Y, -0.3F, BE_Y, 0.3F, ESPADA_X, -2.1F, ESPADA_Y, 0, TRONCO_X, -0.3F},
                {45, BD_X, -2.75F, BE_X, -2.75F, BD_Y, -0.3F, BE_Y, 0.3F, ESPADA_X, -2.0F, ESPADA_Y, 0, TRONCO_X, -0.45F, ALTURA, -1},
                {50, BD_X, -1.0F, BE_X, -1.0F, BD_Y, -0.4F, BE_Y, 0.4F, ESPADA_X, 2.0F, ESPADA_Y, 0, TRONCO_X, 0.55F, ALTURA, 5, PD_X, -1.4F, CD_X, 1.6F, PE_X, 0.1F, CE_X, 1.5F},
                {74, BD_X, -1.0F, BE_X, -1.0F, BD_Y, -0.4F, BE_Y, 0.4F, ESPADA_X, 2.0F, ESPADA_Y, 0, TRONCO_X, 0.55F, ALTURA, 5, PD_X, -1.4F, CD_X, 1.6F, PE_X, 0.1F, CE_X, 1.5F},
                {90}};
    }

    static {
        // ajoelhada, apoiada na espada
        float[] joelho = {0, ALTURA, 6, TRONCO_X, 0.6F, CABECA, 0.7F, BD_X, -0.9F, ESPADA_X, 1.9F, PD_X, -1.4F,
                CD_X, 1.6F, PE_X, 0.1F, CE_X, 1.5F};
        float[] fim = joelho.clone();
        fim[0] = Integer.MAX_VALUE;
        QUADROS[DORMINDO] = new float[][]{joelho, fim};
        float[] espera = joelho.clone(), olha = joelho.clone();
        espera[0] = 55;
        olha[0] = 68;
        olha[6] = 0; // ergue a cabeça antes de levantar
        QUADROS[PREPARAR] = new float[][]{joelho, espera, olha,
                {105, CABECA, 0, BD_X, -0.4F},
                {122, BD_X, -3.0F, ESPADA_X, -0.3F, TRONCO_X, -0.35F, CABECA, -0.4F},
                {128, BD_X, -0.7F, ESPADA_X, 1.0F, TRONCO_X, 0.6F, ALTURA, 3, PD_X, -1.0F, CD_X, 1.2F, CE_X, 0.8F},
                {142, BD_X, -0.7F, ESPADA_X, 1.0F, TRONCO_X, 0.6F, ALTURA, 3, PD_X, -1.0F, CD_X, 1.2F, CE_X, 0.8F},
                {160}};
    }

    private static float[] montar(float[] quadro) {
        float[] pose = DESCANSO.clone();
        for (int i = 1; i < quadro.length; i += 2) pose[(int) quadro[i]] = quadro[i + 1];
        return pose;
    }

    public static float[] pose(int golpe, float tempo) {
        if (golpe == NADA) return DESCANSO.clone();
        float[][] quadros = QUADROS[golpe];
        for (int i = 1; i < quadros.length; i++) {
            if (tempo > quadros[i][0]) continue;
            float[] a = montar(quadros[i - 1]), b = montar(quadros[i]);
            float f = Math.max(0, (tempo - quadros[i - 1][0]) / (quadros[i][0] - quadros[i - 1][0]));
            // pancadas (quadros curtos) aceleram; o resto suaviza nas pontas
            f = quadros[i][0] - quadros[i - 1][0] <= 6 ? f * f : f * f * (3 - 2 * f);
            for (int c = 0; c < CANAIS; c++) a[c] += (b[c] - a[c]) * f;
            return a;
        }
        return DESCANSO.clone();
    }

    /** Ticks em que a pancada acerta (usados pelo dano e pelo tremor de tela). */
    public static boolean impacto(int golpe, int tick) {
        return switch (golpe) {
            case CUTELO -> tick == 38;
            case PREPARAR -> tick == 128;
            case VARRIDA -> tick == 29;
            case COMBO -> tick == 24 || tick == 43 || tick == 76;
            case SALTO -> tick == 44;
            case NOVA -> tick == 50 || tick == 58 || tick == 66;
            default -> false;
        };
    }
}

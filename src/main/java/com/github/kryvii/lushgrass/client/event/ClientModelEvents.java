package com.github.kryvii.lushgrass.client.event;

import com.github.kryvii.lushgrass.LushGrass;
import com.github.kryvii.lushgrass.client.model.ConfigurableGrassBlockModel;
import com.github.kryvii.lushgrass.client.model.GrassBlockTuftModel;
import java.util.Map;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;

public final class ClientModelEvents {
    private static final Identifier FULL_GRASS_BLOCK_MODEL =
            Identifier.fromNamespaceAndPath(LushGrass.MOD_ID, "block/grass_block_full");
    private static final Identifier FULL_SNOWY_GRASS_BLOCK_MODEL =
            Identifier.fromNamespaceAndPath(LushGrass.MOD_ID, "block/grass_block_snow_full");
    private static final Identifier GRASS_TUFT_MODEL =
            Identifier.fromNamespaceAndPath(LushGrass.MOD_ID, "block/grass_tuft");

    private static final StandaloneModelKey<BlockStateModel> FULL_GRASS_BLOCK_KEY =
            new StandaloneModelKey<>(FULL_GRASS_BLOCK_MODEL::toString);
    private static final StandaloneModelKey<BlockStateModel> FULL_SNOWY_GRASS_BLOCK_KEY =
            new StandaloneModelKey<>(FULL_SNOWY_GRASS_BLOCK_MODEL::toString);
    private static final StandaloneModelKey<BlockStateModel> GRASS_TUFT_KEY =
            new StandaloneModelKey<>(GRASS_TUFT_MODEL::toString);

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ClientModelEvents::registerStandaloneModels);
        modEventBus.addListener(EventPriority.LOWEST, ClientModelEvents::modifyBakedModels);
    }

    private static void registerStandaloneModels(ModelEvent.RegisterStandalone event) {
        event.register(FULL_GRASS_BLOCK_KEY, SimpleUnbakedStandaloneModel.blockStateModel(FULL_GRASS_BLOCK_MODEL));
        event.register(
                FULL_SNOWY_GRASS_BLOCK_KEY,
                SimpleUnbakedStandaloneModel.blockStateModel(FULL_SNOWY_GRASS_BLOCK_MODEL)
        );
        event.register(GRASS_TUFT_KEY, SimpleUnbakedStandaloneModel.blockStateModel(GRASS_TUFT_MODEL));
    }

    private static void modifyBakedModels(ModelEvent.ModifyBakingResult event) {
        BlockState grassState =
                Blocks.GRASS_BLOCK.defaultBlockState().setValue(BlockStateProperties.SNOWY, false);
        BlockState snowyGrassState =
                Blocks.GRASS_BLOCK.defaultBlockState().setValue(BlockStateProperties.SNOWY, true);
        Map<BlockState, BlockStateModel> models = event.getBakingResult().blockStateModels();
        BlockStateModel grassModel = models.get(grassState);
        BlockStateModel snowyGrassModel = models.get(snowyGrassState);
        BlockStateModel grassTuftModel = event.getBakingResult().standaloneModels().get(GRASS_TUFT_KEY);
        BlockStateModel fullGrassModel = event.getBakingResult().standaloneModels().get(FULL_GRASS_BLOCK_KEY);
        BlockStateModel fullSnowyGrassModel =
                event.getBakingResult().standaloneModels().get(FULL_SNOWY_GRASS_BLOCK_KEY);
        if (grassModel == null
                || snowyGrassModel == null
                || grassTuftModel == null
                || fullGrassModel == null
                || fullSnowyGrassModel == null) {
            LushGrass.LOGGER.warn(
                    "Could not wrap grass block models. grass={}, snowy_grass={}, grass_tuft={}, full_grass={}, full_snowy_grass={}",
                    grassModel != null,
                    snowyGrassModel != null,
                    grassTuftModel != null,
                    fullGrassModel != null,
                    fullSnowyGrassModel != null
            );
            return;
        }

        models.put(grassState, new GrassBlockTuftModel(fullGrassModel, grassModel, grassTuftModel));
        models.put(snowyGrassState, new ConfigurableGrassBlockModel(fullSnowyGrassModel, snowyGrassModel));
    }

    private ClientModelEvents() {
    }
}

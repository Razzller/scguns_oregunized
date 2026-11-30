package top.ribs.scguns.common.item.oregun;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.razetka.scguns_oregunized.client.render.ElectrumGunRenderer;
import top.ribs.scguns.client.render.gun.animated.AnimatedGunRenderer;
import top.ribs.scguns.item.animated.AnimatedAirGunItem;
import top.ribs.scguns.item.animated.AnimatedUnderWaterGunItem;

import java.util.function.Consumer;

public class AnimatedUnderwaterElectrumGunItem extends AnimatedUnderWaterGunItem {
    private final String gunID;

    public AnimatedUnderwaterElectrumGunItem(Properties properties, String path, SoundEvent reloadSoundMagOut, SoundEvent reloadSoundMagIn, SoundEvent reloadSoundEnd, SoundEvent boltPullSound, SoundEvent boltReleaseSound) {
        super(properties, path, reloadSoundMagOut, reloadSoundMagIn, reloadSoundEnd, boltPullSound, boltReleaseSound);
        this.gunID = path;
    }

    @OnlyIn(Dist.CLIENT)
    private AnimatedGunRenderer getRenderer() {
        return new ElectrumGunRenderer(new ResourceLocation("scguns", this.gunID));
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {

        consumer.accept(new IClientItemExtensions() {
            private AnimatedGunRenderer renderer;

            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = getRenderer();
                }
                return this.renderer;
            }
        });
    }
}

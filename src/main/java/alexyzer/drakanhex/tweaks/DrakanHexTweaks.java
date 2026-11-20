package alexyzer.drakanhex.tweaks;

import alexyzer.drakanhex.tweaks.brainsweep.ItemIngredient;
import at.petrak.hexcasting.common.lib.HexRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
import net.neoforged.fml.common.Mod;

import static alexyzer.drakanhex.tweaks.DrakanHexTweaks.*;

@Mod(MODID)
@EventBusSubscriber(modid = MODID)
public class DrakanHexTweaks {
    public static final String MODID = "drakanhex_tweaks";
    public static final String NAMESPACE = "drakanhex";
    public static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        event.register(HexRegistries.BRAINSWEEPEE_INGREDIENT, helper -> {
            helper.register(ResourceLocation.fromNamespaceAndPath(NAMESPACE, "item_type"), ItemIngredient.TYPE);
        });
    }
}

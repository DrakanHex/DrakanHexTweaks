package alexyzer.drakanhex.tweaks.brainsweep;

import at.petrak.hexcasting.common.recipe.ingredient.brainsweep.BrainsweepeeIngredient;
import at.petrak.hexcasting.common.recipe.ingredient.brainsweep.BrainsweepeeIngredientType;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Map;

public class ItemIngredient extends BrainsweepeeIngredient {

    public final Item item;

    public ItemIngredient(Item item) {
        this.item = item;
    }

    @Override
    public BrainsweepeeIngredientType<?> getType() {
        return TYPE;
    }

    @Override
    public boolean test(Entity entity, ServerLevel level) {
        return entity instanceof ItemEntity itemEntity &&
               itemEntity.getItem().getItem() == item;
    }

    @Override
    public Component getName() {
        return Component.translatable(item.getDescriptionId());
    }

    @Override
    public List<Component> getTooltip(boolean advanced) {
        return List.of(
                getName(),
                BrainsweepeeIngredient.getModNameComponent(BuiltInRegistries.ITEM.getKey(item).getNamespace())
        );
    }

    @Override
    public String getSomeKindOfReasonableIDForEmi() {
        var resLoc = BuiltInRegistries.ITEM.getKey(item);
        return resLoc.getNamespace() + "//" + resLoc.getPath();
    }

    private static final Map<Item, ItemEntity> CACHED_ITEM_ENTITIES = new Object2ObjectOpenHashMap<>();

    /**
     * See {@linkplain BrainsweepeeIngredient#getCachedExampleEntity(EntityType, Level)}
     **/
    @Override
    public List<Entity> exampleEntities(Level level) {
        if (!level.isClientSide)
            return List.of(new ItemEntity(level, 0, 0, 0, item.getDefaultInstance()));

        return List.of(CACHED_ITEM_ENTITIES.computeIfAbsent(
                item,
                item_ -> new ItemEntity(level, 0, 0, 0, item.getDefaultInstance()))
        );
    }

    public static final BrainsweepeeIngredientType<ItemIngredient> TYPE = new BrainsweepeeIngredientType<>() {

        public static final MapCodec<ItemIngredient> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(itemIngredient -> itemIngredient.item)
        ).apply(instance, ItemIngredient::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, ItemIngredient> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.registry(Registries.ITEM), itemIngredient -> itemIngredient.item,
                ItemIngredient::new
        );

        @Override
        public MapCodec<ItemIngredient> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ItemIngredient> streamCodec() {
            return STREAM_CODEC;
        }
    };
}

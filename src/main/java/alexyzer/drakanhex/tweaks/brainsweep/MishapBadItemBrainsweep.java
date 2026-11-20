package alexyzer.drakanhex.tweaks.brainsweep;

import at.petrak.hexcasting.api.casting.ParticleSpray;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.mishaps.Mishap;
import at.petrak.hexcasting.api.pigment.FrozenPigment;
import at.petrak.hexcasting.api.utils.TreeList;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MishapBadItemBrainsweep extends Mishap {
    public final ItemEntity item;
    public final BlockPos block;

    public MishapBadItemBrainsweep(ItemEntity item, BlockPos block) {
        this.item = item;
        this.block = block;
    }

    @Override
    public @NotNull FrozenPigment accentColor(@NotNull CastingEnvironment castingEnvironment, @NotNull Mishap.Context context) {
        return dyeColor(DyeColor.GREEN);
    }

    @Override
    public @NotNull TreeList<Iota> execute(@NotNull CastingEnvironment env, @NotNull Mishap.Context context, @NotNull TreeList<Iota> stack) {
        item.setDeltaMovement(item.getDeltaMovement().add((Math.random() - 0.5) * 0.33, 0.33, (Math.random() - 0.5) * 0.33));
        return stack;
    }

    @Override
    public @NotNull ParticleSpray particleSpray(@NotNull CastingEnvironment env) {
        return ParticleSpray.burst(Vec3.atCenterOf(block), 1.0, 20);
    }

    @Override
    protected @Nullable Component errorMessage(@NotNull CastingEnvironment env, @NotNull Mishap.Context context) {
        return error("bad_brainsweep", blockAtPos(env, block));
    }
}

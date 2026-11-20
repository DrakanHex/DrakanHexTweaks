package alexyzer.drakanhex.tweaks.mixin;

import alexyzer.drakanhex.tweaks.brainsweep.MishapBadItemBrainsweep;
import at.petrak.hexcasting.api.casting.OperatorUtils;
import at.petrak.hexcasting.api.casting.ParticleSpray;
import at.petrak.hexcasting.api.casting.castables.SpellAction;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.iota.EntityIota;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.mishaps.*;
import at.petrak.hexcasting.common.casting.actions.spells.great.OpBrainsweep;
import at.petrak.hexcasting.common.recipe.BrainsweepRecipe;
import at.petrak.hexcasting.common.recipe.HexRecipeStuffRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(OpBrainsweep.class)
public class OpBrainsweepMixin {
    @Inject(
            method = "execute",
            at = @At(
                    value = "INVOKE",
                    target = "Lat/petrak/hexcasting/api/casting/OperatorUtils;getMob(Ljava/util/List;Lnet/minecraft/server/level/ServerLevel;II)Lnet/minecraft/world/entity/Mob;"
            ),
            cancellable = true
    )
    public void execute(List<? extends Iota> args, CastingEnvironment env, CallbackInfoReturnable<SpellAction.Result> cir) {
        var level = env.getWorld();

        var entity = drakanhex$getMobOrItem(args, level, 0, 2);
        if (!(entity instanceof ItemEntity itemEntity)) return;
        var blockPos = OperatorUtils.getBlockPos(args, 1, 2);

        env.assertEntityInRange(itemEntity);
        env.assertPosInRangeForEditing(blockPos);

        var block = level.getBlockState(blockPos);
        var recipe = level.getRecipeManager()
                .getAllRecipesFor(HexRecipeStuffRegistry.BRAINSWEEP_TYPE.get())
                .stream()
                .map(RecipeHolder::value)
                .filter(recipe_ -> recipe_.matches(block, itemEntity, level))
                .findAny()
                .orElse(null);
        if (recipe == null) throw new MishapBadItemBrainsweep(itemEntity, blockPos);

        cir.setReturnValue(new SpellAction.Result(
                env_ -> {
                    var newBlock = BrainsweepRecipe.copyProperties(block, recipe.result());
                    if (level.setBlockAndUpdate(blockPos, newBlock))
                        itemEntity.getItem().shrink(1);

                    level.playSound(null, itemEntity, SoundEvents.PLAYER_LEVELUP, SoundSource.AMBIENT, 0.5f, 0.8f);
                },
                recipe.mediaCost(),
                List.of(
                        ParticleSpray.cloud(itemEntity.position(), 1.0, 20),
                        ParticleSpray.burst(Vec3.atCenterOf(blockPos), 0.3, 100)
                ),
                1
        ));
        cir.cancel();
    }

    @Unique
    private static Entity drakanhex$getMobOrItem(List<? extends Iota> args, ServerLevel level, int idx, int argc) {
        if (idx < 0 || idx >= args.size())
            throw new MishapNotEnoughArgs(idx + 1, args.size());

        var iota = args.get(idx);
        if (!(iota instanceof EntityIota entityIota))
            throw MishapInvalidIota.Companion.ofType(iota, argc == 0 ? idx : argc - (idx + 1), "mob_or_item");

        return entityIota.getEntity(level);
    }
}

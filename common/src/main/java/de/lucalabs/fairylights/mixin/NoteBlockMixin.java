package de.lucalabs.fairylights.mixin;

import de.lucalabs.fairylights.main.blocks.FairyLightBlocks;
import de.lucalabs.fairylights.main.blocks.FastenerBlock;
import de.lucalabs.fairylights.main.sounds.FairyLightSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A note block that a fastener hangs from rings like a bell. */
@Mixin(NoteBlock.class)
public class NoteBlockMixin {
    @Inject(method = "triggerEvent", at = @At("HEAD"), cancellable = true)
    private void ringBell(final BlockState state, final Level level, final BlockPos pos, final int b0, final int b1, final CallbackInfoReturnable<Boolean> cir) {
        final BlockState below = level.getBlockState(pos.below());
        if (below.is(FairyLightBlocks.FASTENER) && below.getValue(FastenerBlock.FACING) == Direction.DOWN) {
            final int note = state.getValue(NoteBlock.NOTE);
            level.addParticle(ParticleTypes.NOTE, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, note / 24.0, 0.0, 0.0);
            level.playSound(null, pos, FairyLightSounds.JINGLE_BELL, SoundSource.RECORDS, 3.0F, NoteBlock.getPitchFromNote(note));
            cir.setReturnValue(true);
        }
    }
}

package nl.melonstudios.create.block.compat;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import nl.melonstudios.create.tileentity.compat.TileEntityMysticalMechanicsConverterC2MM;

import java.util.List;

import javax.annotation.Nullable;

public class BlockMysticalMechanicsConverterC2MM extends BlockMysticalMechanicsConverterBase {
    // state.getValue(FACING) is create's side
    // state.getValue(FACING).getOpposite() is Mystical Mechanics' side
    // On a real block create's side would be to the east when you stand on top
    // of the block.
    public BlockMysticalMechanicsConverterC2MM(Material blockMaterialIn, MapColor blockMapColorIn) {
        // This is just a shaft after all.
        super(blockMaterialIn, blockMapColorIn);

        this.setRegistryName("mystical_mechanics_converter_c2mm");
    }

    @Nullable
    @Override
    public TileEntity createNewTileEntity(World worldIn, int meta) {
        return new TileEntityMysticalMechanicsConverterC2MM();
    }

    @Override
    public void addInformation(ItemStack stack, World player, List<String> tooltip, ITooltipFlag advanced) {
        super.addInformation(stack, player, tooltip, advanced);
        tooltip.add(I18n.format("tooltip.create.mystical_mechanics_converter.c2mm"));
    }
}

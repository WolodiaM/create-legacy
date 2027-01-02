package nl.melonstudios.create.block.compat;

import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import nl.melonstudios.create.init.ItemInit;
import nl.melonstudios.create.util.BlockProperties;
import nl.melonstudios.create.tileentity.compat.TileEntityMysticalMechanicsConverter;
import nl.melonstudios.create.block.BlockKineticDirectionalBase;

import java.util.List;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class BlockMysticalMechanicsConverter extends BlockKineticDirectionalBase implements ITileEntityProvider {
    private boolean c2mm;
    // state.getValue(FACING) is create's side
    // state.getValue(FACING).getOpposite() is Mystical Mechanics' side
    // On a real block create's side would be to the east when you stand on top
    // of the block.
    public BlockMysticalMechanicsConverter(Material blockMaterialIn, MapColor blockMapColorIn, boolean c2mm /* mm2c otherwise */) {
        // This is just a shaft after all.
        super(blockMaterialIn, blockMapColorIn);
        this.c2mm = c2mm;
        if (this.c2mm) {
            this.setRegistryName("mystical_mechanics_converter_c2mm");
        } else /*mm2c*/ {
            this.setRegistryName("mystical_mechanics_converter_mm2c");
        }
        this.setUnlocalizedName("create.mystical_mechanics_converter");

        this.setResistance(BlockProperties.STONE_RESISTANCE);
        this.setHardness(BlockProperties.STONE_HARDNESS);

        this.setHarvestLevel("pickaxe", 0);

        this.setCreativeTab(ItemInit.TAB_CREATE);

        this.setDefaultState(this.getDefaultState().withProperty(FACING, EnumFacing.NORTH));
    }

    @Nullable
    @Override
    public TileEntity createNewTileEntity(World worldIn, int meta) {
        return new TileEntityMysticalMechanicsConverter(this.c2mm ? TileEntityMysticalMechanicsConverter.DIR_C2MM : TileEntityMysticalMechanicsConverter.DIR_MM2C);
    }

    @Override
    public boolean hasShaftTowards(World world, BlockPos pos, IBlockState state, EnumFacing side) {
        // Create shaft only on create side
        return side == state.getValue(FACING);
    }

    @Override
    public EnumFacing.Axis getRotationAxis(IBlockState state) {
        // Rotate over axis going trough both interesting sides
        return state.getValue(FACING).getAxis();
    }

    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
        // If neighbor changed, then mystical mechanics has some movement
        super.neighborChanged(state, world, pos, blockIn, fromPos);
        // Push that movement into TE
        TileEntityMysticalMechanicsConverter te = (TileEntityMysticalMechanicsConverter) world.getTileEntity(pos);
        te.updateMMOutput(false);
    }

    // Notify TE in case block is broken before removing it
    @Override
    public void breakBlock(World world, @Nonnull BlockPos pos, @Nonnull IBlockState state) {
        TileEntityMysticalMechanicsConverter te = (TileEntityMysticalMechanicsConverter)world.getTileEntity(pos);
        te.breakBlock();
        super.breakBlock(world, pos, state);
    }

    // Fix broken placement. Maybe bug is somewhere it my code, and maybe I use
    // wrong face everywhere else, but it is easier to just add this override ;)
    @Nullable
    @Override
    public EnumFacing getPreferredFacing(World world, BlockPos pos) {
        EnumFacing f = super.getPreferredFacing(world, pos);
        if (f == null)
            return null;
        return f.getOpposite();
    }

    @Override
    public void addInformation(ItemStack stack, World player, List<String> tooltip, ITooltipFlag advanced) {
        super.addInformation(stack, player, tooltip, advanced);
        if (this.c2mm) {
            tooltip.add(I18n.format("tooltip.create.mystical_mechanics_converter.c2mm"));
        } else /*mm2c*/ {
            tooltip.add(I18n.format("tooltip.create.mystical_mechanics_converter.mm2c"));
        }
    }
}

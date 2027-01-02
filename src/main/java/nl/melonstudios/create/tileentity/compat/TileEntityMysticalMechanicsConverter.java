package nl.melonstudios.create.tileentity.compat;

import com.melonstudios.melonlib.misc.BlockStateProperties;
import net.minecraft.util.EnumFacing;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import nl.melonstudios.create.tileentity.TileEntityKineticGeneratorBase;
import mysticalmechanics.api.DefaultMechCapability;
import mysticalmechanics.api.IMechCapability;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import static mysticalmechanics.api.MysticalMechanicsAPI.MECH_CAPABILITY;

public class TileEntityMysticalMechanicsConverter extends TileEntityKineticGeneratorBase {
    protected IMechCapability mechCapability;
    protected boolean hasPoweredMM = false;
    protected int direction = 0;
    public static final int DIR_C2MM = 1;
    public static final int DIR_MM2C = 2;

    // Constructor
    public TileEntityMysticalMechanicsConverter(int direction) {
        super();
        this.mechCapability = new ConverterMechCapability();
        this.direction = direction;
    }

    // Helpers
    @SideOnly(Side.CLIENT)
    public EnumFacing getRenderFacing() {
        return this.getCreateSide();
    }

    protected EnumFacing getCreateSide() {
        return this.getState().getValue(BlockStateProperties.FACING);
    }

    protected EnumFacing getMMSide() {
        return this.getState().getValue(BlockStateProperties.FACING).getOpposite();
    }

    protected boolean isC2MM() {
        return this.direction == DIR_C2MM;
    }

    protected boolean isMM2C() {
        return this.direction == DIR_MM2C;
    }

    // Create IO
    @SideOnly(Side.CLIENT)
    public EnumFacing.Axis getRenderAxis() {
        return this.getCreateSide().getAxis();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.world == null || this.world.isRemote) return;
        // If c2MM -> Need to tick mystical mechanics output too.
        if (this.isC2MM()) {
            this.hasPoweredMM = this.getSpeed() != 0;
            // Here we want create facing.
            // NOTE: Create operate on rotation direction and its speed.
            // Mystical Mechanics operates on power, and somehow calculates speed from it.
            float new_power = Math.abs(this.getSpeed());
            this.mechCapability.setPower(new_power, this.getCreateSide());
            // System.out.println("Adding power to MM side (" + new_power + ")");
        }
    }

    @Override
    public float getGeneratedSpeed() {
        if (this.isMM2C()) {
            System.out.println("MM power for generator: " + this.mechCapability.getPower(this.getMMSide()));
            return (float) this.mechCapability.getPower(this.getMMSide());
        }
        return 0.0F;
    }

    // MM IO
    public void updateMMOutput(boolean depower) {
        this.markDirty();
        if (this.isMM2C()) {
            this.updateGeneratedRotation();
            this.sync();
            return;
        }
        System.out.println("Propagating MM energy");
        EnumFacing mm_facing = this.getMMSide();
        // So, we take TE in the MM side's direction
        TileEntity te = world.getTileEntity(pos.offset(mm_facing));
        // Something updated us, but no IMechCapability holder - nothing to do
        if (te == null || !te.hasCapability(MECH_CAPABILITY, mm_facing)) {
            return;
        }
        IMechCapability mech = te.getCapability(MECH_CAPABILITY, mm_facing);
        if (mech.isInput(mm_facing)) {
            if (depower) {
                // No more power, converter direction changed.
                // this.mechCapability.setPower(0.0F, this.getCreateSide());
                mech.setPower(0.0F, mm_facing);
            } else {
                // Probably create updates us, as we are connected to input - power it.
                // Also, skip this if it would lead to less power.
                mech.setPower(this.mechCapability.getPower(this.getCreateSide()), mm_facing);
            }
        }
    }

    public void breakBlock() {
        this.mechCapability.setPower(0, null);
        if (this.hasPoweredMM) {
            this.updateMMOutput(true);
        }
    }

    @Override
    public void initialize() {
        this.markDirty();
        this.updateGeneratedRotation();
        this.sync();
    }

    // MM capabilities and their NBT serialization
    @Override
    public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) {
        EnumFacing mm_facing = this.getMMSide();
        if (capability == MECH_CAPABILITY && facing == mm_facing) {
            return true;
        }
        return super.hasCapability(capability, facing);
    }

    @Nullable
    @Override
    public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing facing) {
        EnumFacing mm_facing = this.getMMSide();
        if (capability == MECH_CAPABILITY && facing == mm_facing) {
            return (T) this.mechCapability;
        }
        return super.getCapability(capability, facing);
    }

    @Nonnull
    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        this.mechCapability.writeToNBT(compound);
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        this.mechCapability.readFromNBT(compound);
    }

    // Our "capabilities" as seen by Mystical Mechanics
    class ConverterMechCapability extends DefaultMechCapability {
        // Just output
        @Override
        public boolean isInput(EnumFacing from) {
            if (isMM2C()) {
                return true;
            }
            return false;
        }

        @Override
        public boolean isOutput(EnumFacing from) {
            if (isC2MM()) {
                return true;
            }
            return false;
        }

        // Some glue
        @Override
        public void onPowerChange() {
            if (isMM2C()) {
                System.out.println("Changed power to " + this.power);
            }
            updateMMOutput(false);
        }
    }
}

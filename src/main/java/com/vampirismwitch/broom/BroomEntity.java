package com.vampirismwitch.broom;

import com.vampirismwitch.VampirismWitch;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * A placed witch broom. It hovers where it was placed. A witch sitting on it flies it:
 * movement comes from {@link BroomControlPayload} (WASD, jump = up, left shift = down).
 * Movement is simulated on the server only.
 */
public class BroomEntity extends Entity {
    /**
     * Top horizontal speed in blocks per tick (0.70 = about 14.0 blocks/s).
     * Vanilla creative flight is about 10.9 blocks/s. Tune this to be "a bit faster than
     * the Vampirism bat form" once the bat's real speed is known.
     */
    public static final double SPEED = 0.70;
    /** Vertical speed relative to {@link #SPEED}. */
    private static final double VERTICAL_FACTOR = 0.75;
    private static final double ACCELERATION = 0.22;
    private static final double DRAG = 0.78;
    /** Controls older than this many ticks are ignored (client stopped sending). */
    private static final int INPUT_TIMEOUT_TICKS = 6;

    private final InterpolationHandler interpolation = new InterpolationHandler(this, 2);
    private float forward;
    private float strafe;
    private boolean ascend;
    private boolean descend;
    private int lastInputTick = -1000;
    private boolean dismountAllowed;

    public BroomEntity(EntityType<? extends BroomEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public ItemStack getItem() {
        return new ItemStack(VampirismWitch.WITCH_BROOM.get());
    }

    /** Called from the network handler on the server. */
    public void setControls(float forward, float strafe, boolean ascend, boolean descend) {
        this.forward = Float.isFinite(forward) ? Mth.clamp(forward, -1.0F, 1.0F) : 0.0F;
        this.strafe = Float.isFinite(strafe) ? Mth.clamp(strafe, -1.0F, 1.0F) : 0.0F;
        this.ascend = ascend;
        this.descend = descend;
        this.lastInputTick = this.tickCount;
    }

    /** True only while the broom itself is dismounting its rider (Right Shift, lost skill, ...). */
    public boolean isDismountAllowed() {
        return this.dismountAllowed;
    }

    /** Dismount the rider on purpose. Plain left shift never reaches this. */
    public void dismountRider() {
        this.clearControls();
        Entity rider = this.getFirstPassenger();
        this.dismountAllowed = true;
        try {
            this.ejectPassengers();
            if (rider != null) rider.resetFallDistance();
            this.resetFallDistance();
        } finally {
            this.dismountAllowed = false;
        }
    }

    public void clearControls() {
        this.forward = 0.0F;
        this.strafe = 0.0F;
        this.ascend = false;
        this.descend = false;
        this.lastInputTick = -1000;
    }

    @Override
    public InterpolationHandler getInterpolation() {
        return this.interpolation;
    }

    @Override
    public void tick() {
        super.tick();
        this.resetFallDistance();
        if (this.getFirstPassenger() instanceof Player passenger) passenger.resetFallDistance();
        if (this.level().isClientSide()) {
            this.interpolation.interpolate();
            return;
        }

        if (this.getFirstPassenger() instanceof Player rider) {
            float difference = Mth.wrapDegrees(rider.getYRot() - this.getYRot());
            this.setYRot(this.getYRot() + Mth.clamp(difference * 0.35F, -18.0F, 18.0F));
            this.setXRot(0.0F);
            // Vanilla dismounts a rider that sneaks. Left shift must only fly down,
            // so the sneak flag is cleared before the rider's own tick checks it.
            rider.setShiftKeyDown(false);
            if (!BroomRules.canUse(rider)) {
                this.dismountRider();
                return;
            }
            this.fly(rider);
        } else {
            this.clearControls();
            // A stationary platform must not drift underneath standing players.
            this.setDeltaMovement(Vec3.ZERO);
        }
    }

    private void fly(Player rider) {
        boolean fresh = this.tickCount - this.lastInputTick <= INPUT_TIMEOUT_TICKS;
        float f = fresh ? this.forward : 0.0F;
        float s = fresh ? this.strafe : 0.0F;
        double up = fresh ? (this.ascend ? 1.0 : 0.0) - (this.descend ? 1.0 : 0.0) : 0.0;

        float yaw = rider.getYRot() * Mth.DEG_TO_RAD;
        double sin = Mth.sin(yaw);
        double cos = Mth.cos(yaw);
        // Forward is (-sin, cos); strafe is positive to the left, which is (cos, sin).
        double dx = -sin * f + cos * s;
        double dz = cos * f + sin * s;
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length > 1.0) {
            dx /= length;
            dz /= length;
        }

        Vec3 current = this.getDeltaMovement();
        boolean hasInput = f != 0.0F || s != 0.0F || up != 0.0;
        Vec3 next;
        if (hasInput) {
            Vec3 target = new Vec3(dx * SPEED, up * SPEED * VERTICAL_FACTOR, dz * SPEED);
            next = current.lerp(target, ACCELERATION);
        } else {
            next = current.scale(DRAG);
        }
        this.setDeltaMovement(next);
        if (next.lengthSqr() > 1.0E-6) this.move(MoverType.SELF, next);
        rider.resetFallDistance();
        this.resetFallDistance();
    }

    @Override
    public boolean canBeCollidedWith(Entity other) {
        return !this.isRemoved() && (other == null || (!this.isPassengerOfSameVehicle(other)
                && other.getBoundingBox().minY >= this.getBoundingBox().maxY - 0.12));
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) { }
    @Override protected void readAdditionalSaveData(ValueInput input) { }
    @Override protected void addAdditionalSaveData(ValueOutput output) { }
}

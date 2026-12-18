// Example addon (lives in YOUR OTHER MOD, not in the API). Registration is NOT automatic:
//
// Fabric  - add to the addon's fabric.mod.json:
//   "entrypoints": { "abilityapi": ["org.mythic_goose.amalgamation.testmod.ExampleAddon"] },
//   "depends": { "amalgamation": "*" }
//
// NeoForge - in the addon's @Mod constructor:
//   modBus.addListener((RegisterAbilitiesEvent e) -> new ExampleAddon().registerAbilities());
//   (and declare a dependency on amalgamation in neoforge.mods.toml)
//
// Lang: see examples/testmod_en_us.json

package org.mythic_goose.amalgamation.testmod;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.mythic_goose.amalgamation.api.abilities_v1.*;
import org.mythic_goose.amalgamation.api.registry_v1.RegistryEntry;
import org.mythic_goose.amalgamation.platform.Services;

import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

public class ExampleAddon implements AbilityInitializer {
    public static final String MOD_ID = "examplemod";

    public static final Identifier FIREBALL_ID = id("fireball");
    public static final Identifier DASH_ID = id("dash");
    public static final Identifier HEAL_ID = id("heal");
    public static final Identifier LIGHTNING_ID = id("lightning_strike");
    public static final Identifier FROST_NOVA_ID = id("frost_nova");

    // ---- Items (call ExampleAddon.init() from your normal mod init so these register) ----

    /** Permanent unlock: right-click to learn Fireball forever. */
    public static final RegistryEntry<Item> FIRE_INJECTION = Services.PLATFORM.register(
            BuiltInRegistries.ITEM, id("fire_injection"),
            () -> new AbilityInjectionItem(props("fire_injection").stacksTo(1), FIREBALL_ID));

    /** One injection, five abilities. Any number of abilities can go in a single injection. */
    public static final RegistryEntry<Item> HERO_INJECTION = Services.PLATFORM.register(
            BuiltInRegistries.ITEM, id("hero_injection"),
            () -> new AbilityInjectionItem(props("hero_injection").stacksTo(1),
                    FIREBALL_ID, DASH_ID, HEAL_ID, LIGHTNING_ID, FROST_NOVA_ID));

    /** Temporary: Fireball only while this is in a hand. */
    public static final RegistryEntry<Item> FIRE_GLOVE = Services.PLATFORM.register(
            BuiltInRegistries.ITEM, id("fire_glove"),
            () -> new FireGloveItem(props("fire_glove").stacksTo(1)));

    /** Container: holds other items (via DataComponents.CONTAINER); their abilities apply while it is in the inventory. */
    public static final RegistryEntry<Item> FIRE_POUCH = Services.PLATFORM.register(
            BuiltInRegistries.ITEM, id("fire_pouch"),
            () -> new FirePouchItem(props("fire_pouch").stacksTo(1)));

    public static void init() { /* forces the static registrations above */ }

    private static Identifier id(String path) { return Identifier.fromNamespaceAndPath(MOD_ID, path); }

    private static Item.Properties props(String path) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(path)));
    }

    // ---- Abilities ----

    @Override
    public void registerAbilities() {
        register(FIREBALL_ID,   AbilitySlotStyle.ORANGE,     Items.FIRE_CHARGE,                            100, ExampleAddon::fireball);
        register(DASH_ID,       AbilitySlotStyle.CYAN,       Items.FEATHER,                                 60, ExampleAddon::dash);
        register(HEAL_ID,       AbilitySlotStyle.RED,        Items.GLISTERING_MELON_SLICE,                   0, 40f, ExampleAddon::heal);          // mana only
        register(LIGHTNING_ID,  AbilitySlotStyle.YELLOW,     Items.LIGHTNING_ROD.waxed().unaffected(),     100, 25f, ExampleAddon::lightningStrike); // mana + cooldown
        register(FROST_NOVA_ID, AbilitySlotStyle.LIGHT_BLUE, Items.BLUE_ICE,                               300, 30f, ExampleAddon::frostNova);    // mana + cooldown
    }

    /** Cooldown-only ability. */
    private static void register(Identifier id, AbilitySlotStyle slot, ItemLike icon, int cooldownTicks,
                                 Consumer<ServerPlayer> action) {
        register(id, slot, icon, cooldownTicks, 0f, action);
    }

    /** Small helper so each ability is just a method. manaCost 0 = free; cooldownTicks 0 = no cooldown. */
    private static void register(Identifier id, AbilitySlotStyle slot, ItemLike icon, int cooldownTicks,
                                 float manaCost, Consumer<ServerPlayer> action) {
        AbilityProperties.Builder props = AbilityProperties.builder()
                .slot(slot)
                .icon(icon)
                .cooldown(cooldownTicks);
        if (manaCost > 0f) props.mana(manaCost);

        AbilityRegistry.register(id, new Ability(props.build()) {
            /** Server only. The API has already checked the player has the ability, it is off cooldown and the resource cost has been paid. */
            @Override
            public void activate(ServerPlayer player) {
                action.accept(player);
            }
        });
    }

    /** Launches a fireball where you're looking. */
    private static void fireball(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) return;

        Vec3 look = player.getLookAngle();
        LargeFireball fireball = new LargeFireball(level, player, look, 1);
        fireball.setPos(
                player.getX() + look.x * 1.5,
                player.getEyeY() - 0.1 + look.y * 1.5,
                player.getZ() + look.z * 1.5);
        level.addFreshEntity(fireball);
        sound(level, player, SoundEvents.BLAZE_SHOOT);
    }

    /** Launches you forward and cancels fall damage from the jump. */
    private static void dash(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) return;

        Vec3 look = player.getLookAngle();
        player.setDeltaMovement(look.x * 1.6, Math.max(look.y * 1.6, 0.25), look.z * 1.6);
        player.syncVelocity = true; // tells the client about the new velocity
        player.resetFallDistance();

        level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.2, player.getZ(),
                12, 0.3, 0.1, 0.3, 0.05);
        sound(level, player, SoundEvents.ENDER_DRAGON_FLAP);
    }

    /** Restores 5 hearts and gives a short burst of regeneration. */
    private static void heal(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) return;

        player.heal(10.0F);
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));

        level.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1.0, player.getZ(),
                8, 0.4, 0.5, 0.4, 0.02);
        sound(level, player, SoundEvents.AMETHYST_BLOCK_CHIME);
    }

    /** Calls down lightning on the block you're looking at (up to 40 blocks away). */
    private static void lightningStrike(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) return;

        HitResult hit = player.pick(40.0, 1.0F, false);
        LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
        if (bolt == null) return;

        bolt.setPos(hit.getLocation());
        bolt.setCause(player);
        level.addFreshEntity(bolt);
    }

    /** Slows and freezes every living thing within 6 blocks (except you). */
    private static void frostNova(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) return;

        AABB area = player.getBoundingBox().inflate(6.0);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != player && e.isAlive())) {
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 3), player);
            target.setTicksFrozen(target.getTicksRequiredToFreeze() + 60);
        }

        level.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 1.0, player.getZ(),
                80, 3.0, 0.6, 3.0, 0.05);
        sound(level, player, SoundEvents.GLASS_BREAK);
    }

    // Some sounds are plain SoundEvents, others are registry holders in 26.x; these overloads accept either.
    private static void sound(ServerLevel level, ServerPlayer player, SoundEvent event) {
        level.playSound(null, player.blockPosition(), event, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private static void sound(ServerLevel level, ServerPlayer player, Holder<SoundEvent> event) {
        sound(level, player, event.value());
    }

    // ---- Provider item: ability while held ----

    public static class FireGloveItem extends Item implements AbilityProvider {
        public FireGloveItem(Properties properties) { super(properties); }

        @Override public AbilityActivation activation() { return AbilityActivation.HAND; }

        @Override public Collection<Identifier> abilities(ItemStack stack) { return List.of(FIREBALL_ID); }
    }

    // ---- Container item: abilities from the items inside it ----
    // Put FireGloveItem-style providers inside via DataComponents.CONTAINER (menu/UI is up to you).

    public static class FirePouchItem extends Item implements AbilityContainer {
        public FirePouchItem(Properties properties) { super(properties); }

        @Override public AbilityActivation activation() { return AbilityActivation.INVENTORY; }
    }
}
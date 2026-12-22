package com.nosiphus.furniture.test;

import com.mrcrayfish.furniture.block.FurnitureHorizontalBlock;
import com.mrcrayfish.furniture.entity.SeatEntity;
import com.mrcrayfish.furniture.tileentity.KitchenSinkBlockEntity;
import com.nosiphus.furniture.Reference;
import com.nosiphus.furniture.block.OvenRangeHoodBlock;
import com.nosiphus.furniture.core.ModBlocks;
import com.nosiphus.furniture.tileentity.SinkBlockEntity;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Function;

/**
 * Uses the furniture the way a player does, and takes a picture of all of it.
 */
public class FurnitureTest implements FabricClientGameTest
{
    private static final BlockPos SPOT = new BlockPos(4, -60, 4);

    @Override
    public void runTest(ClientGameTestContext context)
    {
        try(TestSingleplayerContext world = context.worldBuilder().create())
        {
            TestServerContext server = world.getServer();
            server.runCommand("gamemode survival @a");
            server.runCommand("time set noon");
            this.data(server);
            for(Block seat : List.of(ModBlocks.CHAIR_WHITE_MODERN, ModBlocks.CHAIR_RED_OFFICE, ModBlocks.BAR_STOOL_WHITE, ModBlocks.SOFA_WHITE_MODERN, ModBlocks.TOILET_LIGHT))
            {
                this.seat(context, server, seat);
            }
            this.toggles(context, server);
            this.shower(context, server);
            this.sink(context, server);
            this.storage(context, server);
            this.creativeTab(context, server);
            this.gallery(context, server);
        }
    }

    private void data(TestServerContext server)
    {
        server.runOnServer(s -> {
            for(Block block : ours(BuiltInRegistries.BLOCK.stream().toList()))
            {
                boolean hasDrops = block.getLootTable().map(key -> s.reloadableRegistries().getLootTable(key).getRandomItems(
                        new net.minecraft.world.level.storage.loot.LootParams.Builder(s.overworld())
                                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_STATE, block.defaultBlockState())
                                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.ZERO)
                                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL, ItemStack.EMPTY)
                                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.BLOCK)).isEmpty()).map(empty -> !empty).orElse(false);
                check(hasDrops, block + " drops nothing");
                check(block.defaultBlockState().getFluidState().isEmpty(), block + " is full of water");
            }
            long recipes = s.getRecipeManager().getRecipes().stream().filter(recipe -> recipe.id().identifier().getNamespace().equals(Reference.MOD_ID)).count();
            check(recipes == 222, recipes + " recipes");
        });
    }

    private void seat(ClientGameTestContext context, TestServerContext server, Block seat)
    {
        use(context, server, seat, ItemStack.EMPTY);
        context.waitTicks(5);
        check(ask(server, s -> player(s).getVehicle() instanceof SeatEntity), "The player does not sit on " + seat);
        context.takeScreenshot("seat-" + BuiltInRegistries.BLOCK.getKey(seat).getPath());
        server.runOnServer(s -> player(s).stopRiding());
        context.waitTicks(5);
        check(ask(server, s -> s.overworld().getEntitiesOfClass(SeatEntity.class, new AABB(SPOT).inflate(3)).isEmpty()), "The empty seat stays");
    }

    private void toggles(ClientGameTestContext context, TestServerContext server)
    {
        use(context, server, ModBlocks.OVEN_RANGE_HOOD_LIGHT, ItemStack.EMPTY);
        check(ask(server, s -> !s.overworld().getBlockState(SPOT).getValue(OvenRangeHoodBlock.LIT) && s.overworld().getBlockState(SPOT).getLightEmission() == 0), "The hood stays lit");
        server.runOnServer(s -> click(s, SPOT));
        check(ask(server, s -> s.overworld().getBlockState(SPOT).getLightEmission() == 14), "The hood does not light up");
    }

    private void shower(ClientGameTestContext context, TestServerContext server)
    {
        clear(server);
        server.runCommand("setblock 4 -58 4 nfm:shower_head_light");
        server.runCommand("effect give @a poison 60");
        context.waitTicks(3);
        server.runOnServer(s -> click(s, SPOT.above(2)));
        server.runCommand("tp @a 4.5 -59 4.5 0 60");
        context.waitTicks(40);
        context.takeScreenshot("shower");
        check(ask(server, s -> player(s).getActiveEffects().isEmpty()), "The shower does not wash the poison away");
        server.runOnServer(s -> click(s, SPOT.above(2)));
        context.waitTicks(2);
        server.runCommand("effect give @a poison 60");
        context.waitTicks(20);
        check(ask(server, s -> !player(s).getActiveEffects().isEmpty()), "The shower does not stop");
        server.runCommand("effect clear @a");
        server.runCommand("effect give @a instant_health");
    }

    private void sink(ClientGameTestContext context, TestServerContext server)
    {
        use(context, server, ModBlocks.SINK_LIGHT, new ItemStack(Items.WATER_BUCKET));
        check(ask(server, s -> ((SinkBlockEntity) s.overworld().getBlockEntity(SPOT)).getTank().amount == SinkBlockEntity.CAPACITY / 10), "The bucket does not fill the sink");
        server.runCommand("tp @a 4.5 -59 5.6 180 65");
        context.waitTicks(5);
        context.takeScreenshot("sink");
        use(context, server, ModBlocks.KITCHEN_SINK_WHITE_MODERN, new ItemStack(Items.WATER_BUCKET));
        check(ask(server, s -> ((KitchenSinkBlockEntity) s.overworld().getBlockEntity(SPOT)).getTank().amount > 0), "The bucket does not fill the kitchen sink");
    }

    private void storage(ClientGameTestContext context, TestServerContext server)
    {
        for(Block block : List.of(ModBlocks.CABINET_WHITE_MODERN, ModBlocks.BEDSIDE_CABINET_WHITE_MODERN, ModBlocks.DESK_CABINET_WHITE_MODERN, ModBlocks.KITCHEN_DRAWER_WHITE_MODERN))
        {
            use(context, server, block, ItemStack.EMPTY);
            context.waitTicks(5);
            check(context.computeOnClient(client -> client.player.containerMenu != client.player.inventoryMenu), block + " does not open");
            context.takeScreenshot("storage-" + BuiltInRegistries.BLOCK.getKey(block).getPath());
            close(context, server);
        }
    }

    private void creativeTab(ClientGameTestContext context, TestServerContext server)
    {
        server.runCommand("gamemode creative @a");
        context.waitTicks(5);
        context.setScreen(() -> new net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen(net.minecraft.client.Minecraft.getInstance().player, net.minecraft.client.Minecraft.getInstance().player.connection.enabledFeatures(), true));
        context.waitTicks(3);
        context.runOnClient(client -> ((net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen) client.gui.screen()).setSelectedTab(BuiltInRegistries.CREATIVE_MODE_TAB.getValue(Reference.id("creative_tab"))));
        context.waitTicks(3);
        context.takeScreenshot("creative-tab");
        context.setScreen(() -> null);
    }

    private void gallery(ClientGameTestContext context, TestServerContext server)
    {
        clear(server);
        server.runCommand("gamemode spectator @a");
        List<Block> blocks = server.computeOnServer(s -> ours(BuiltInRegistries.BLOCK.stream().toList()));
        int width = 17;
        server.runOnServer(s -> {
            for(int j = 0; j < blocks.size(); j++)
            {
                BlockPos pos = new BlockPos(100 + 2 * (j % width), -60, 100 + 2 * (j / width));
                s.overworld().setBlock(pos, blocks.get(j).defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        });
        for(int part = 0; part < 3; part++)
        {
            server.runCommand("tp @a 117 -52 %s 180 55".formatted(100 + 12 * part + 14));
            context.waitTicks(30);
            context.takeScreenshot("gallery-" + part);
        }
    }

    /* -------------------------------------------------------------------- */

    private static void close(ClientGameTestContext context, TestServerContext server)
    {
        context.setScreen(() -> null);
        server.runOnServer(s -> player(s).closeContainer());
        context.waitTicks(2);
    }

    private static void clear(TestServerContext server)
    {
        server.runCommand("fill 1 -60 1 8 -55 8 air");
        server.runCommand("kill @e[type=item]");
        server.runCommand("clear @a");
        server.runCommand("tp @a 4.5 -60 7.0 180 45");
    }

    private static void use(ClientGameTestContext context, TestServerContext server, Block block, ItemStack held)
    {
        clear(server);
        server.runOnServer(s -> {
            s.overworld().setBlockAndUpdate(SPOT, block.defaultBlockState());
            player(s).setItemInHand(InteractionHand.MAIN_HAND, held.copy());
        });
        context.waitTicks(3);
        server.runOnServer(s -> click(s, SPOT));
    }

    private static void click(MinecraftServer server, BlockPos pos)
    {
        ServerPlayer player = player(server);
        // Cabinets and drawers only open from the front
        Direction side = player.getMainHandItem().isEmpty() ? server.overworld().getBlockState(pos).getOptionalValue(FurnitureHorizontalBlock.DIRECTION).map(Direction::getOpposite).orElse(Direction.UP) : Direction.UP;
        BlockHitResult hit = new BlockHitResult(Vec3.atLowerCornerWithOffset(pos, 0.3, 1.0, 0.3), side, pos, false);
        player.gameMode.useItemOn(player, server.overworld(), player.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
    }

    private static ServerPlayer player(MinecraftServer server)
    {
        return server.getPlayerList().getPlayers().getFirst();
    }

    private static boolean ask(TestServerContext server, Function<MinecraftServer, Boolean> question)
    {
        return server.<Boolean, RuntimeException>computeOnServer(question::apply);
    }

    private static List<Block> ours(List<Block> blocks)
    {
        return blocks.stream().filter(block -> BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(Reference.MOD_ID)).toList();
    }

    private static void check(boolean success, String failure)
    {
        if(!success)
        {
            throw new AssertionError(failure);
        }
    }
}

package com.Cell_SINON.InstantHealMod.main;
import com.Cell_SINON.InstantHealMod.Recipe.ModRecipeSerializers;
import com.Cell_SINON.InstantHealMod.regi.*;
import com.Cell_SINON.InstantHealMod.regi.tab.InstantHealTabs;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(InstantHealMod.MOD_id)
public class InstantHealMod {
    public static final String MOD_id = "instanthealmod";

    public InstantHealMod() {


        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        InstantHealModBlocks.register(modEventBus);
        // 各登録クラスのregisterメソッドを呼び出す
        InstantHealModPotions.register(modEventBus);
        InstantHealModItems.register(modEventBus);

        InstantHealModEntities.register(modEventBus);



        ModRecipeSerializers.register(modEventBus);
        InstantHealModMenuTypes.register(modEventBus);
        InstantHealTabs.register(modEventBus);



        modEventBus.register(new PotionsRecipes());
    }

}

package com.Cell_SINON.InstantHealMod.block.ChemicalReactor;

import com.Cell_SINON.InstantHealMod.Recipe.ChemicalReactionRecipe;
import com.Cell_SINON.InstantHealMod.regi.InstantHealModEntities;
import com.Cell_SINON.InstantHealMod.regi.InstantHealModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class ChemicalReactorBlockEntity extends BlockEntity implements MenuProvider {

    // --- インベントリとスロット定義 ---
    private final ItemStackHandler itemHandler = new ItemStackHandler(4); // 左入力, 中央入力, 右上出力, 右下出力
    private static final int LEFT_INPUT_SLOT = 0;
    private static final int MIDDLE_INPUT_SLOT = 1;
    private static final int TOP_OUTPUT_SLOT = 2;
    private static final int BOTTOM_OUTPUT_SLOT = 3;

    private LazyOptional<IItemHandler> lazyItemHandler = LazyOptional.empty();


    // --- データ変数 ---
    private int progress = 0;
    private int maxProgress = 78; // 10秒で完成
    protected final ContainerData data;


    // --- コンストラクタ ---
    public ChemicalReactorBlockEntity(BlockPos pPos, BlockState pState) {
        super(InstantHealModEntities.CHEMICAL_REACTOR_BLOCK_ENTITY.get(), pPos, pState);
        this.data = new ContainerData() {
            @Override
            public int get(int pIndex) {
                return switch (pIndex) {
                    case 0 -> ChemicalReactorBlockEntity.this.progress;
                    case 1 -> ChemicalReactorBlockEntity.this.maxProgress;
                    default -> 0;
                };
            }

            @Override
            public void set(int pIndex, int pValue) {
                switch (pIndex) {
                    case 0 -> ChemicalReactorBlockEntity.this.progress = pValue;
                    case 1 -> ChemicalReactorBlockEntity.this.maxProgress = pValue;

                }

            }

            @Override
            public int getCount() {
                return 2;
            }
        };

    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return lazyItemHandler.cast();

        }
        return super.getCapability(cap, side);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyItemHandler = LazyOptional.of(() -> itemHandler);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyItemHandler.invalidate();

    }

    public void drops() {
        // インベントリの中身をコンテナに移し替える
        SimpleContainer inventory = new SimpleContainer(itemHandler.getSlots());
        for (int i = 0; i < itemHandler.getSlots(); i++) {
            inventory.setItem(i, itemHandler.getStackInSlot(i));
        }

        // ワールドにアイテムをドロップさせる
        Containers.dropContents(this.level, this.worldPosition, inventory);
    }


    // --- GUI関連の必須メソッド ---
    @Override
    public Component getDisplayName() {
        return Component.translatable("block.instanthealmod.chemical_reactor"); // langファイルで定義
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer) {
        return new ChemicalReactorMenu(pContainerId, pPlayerInventory, this, this.data); // 後で作成
    }

    public ItemStackHandler getItemHandler() {
        return this.itemHandler;
    }

    // --- データの保存と読み込み ---
    @Override
    protected void saveAdditional(CompoundTag pTag) {
        pTag.put("inventory", itemHandler.serializeNBT());
        pTag.putInt("chemical_reactor_block.progress", progress);

        super.saveAdditional(pTag);
    }

    @Override
    public void load(CompoundTag pTag) {
        super.load(pTag);
        itemHandler.deserializeNBT(pTag.getCompound("inventory"));
        progress = pTag.getInt("chemical_reactor_block.progress");
    }

    // --- Tick処理（機械の心臓部） ---
    public void tick(Level pLevel, BlockPos pPos, BlockState pState) {
        if (hasRecipe()) {
            increaseCraftingProgress();
            setChanged(pLevel, pPos, pState);

            if (hasProgressFinished()) {
                craftItem();
                resetProgress();

            }
        } else {
            resetProgress();
        }

    }

    private boolean hasProgressFinished() {
        return progress >= maxProgress;
    }

    private void increaseCraftingProgress() {
        progress++;

    }

    private boolean hasRecipe() {

        Optional<ChemicalReactionRecipe> recipe = getCurrentRecipe();

        if (recipe.isEmpty()) {
            return false;
        }
        ItemStack result1 = recipe.get().getResultItem(getLevel().registryAccess());
        ItemStack result2 = recipe.get().getResultItem(getLevel().registryAccess());

        
         return  canInsertAmountIntoOutputSlot(result1.getCount()) && canInsertItemIntoOutputSlot(result1.getItem())
         && canInsertAmountIntoOutputSlot(result2.getCount()) && canInsertItemIntoOutputSlot(result2.getItem());
    }

    private Optional<ChemicalReactionRecipe> getCurrentRecipe() {
        // ======================= デバッグコード ここから =======================
        System.out.println("=================================================");
        System.out.println("[DEBUG] getCurrentRecipe() が呼び出されました。");

        // --- ステップ1：検索用のインベントリ(4スロット)を作成 ---
        // (あなたの元のコードと同じロジックです)
        SimpleContainer inventory = new SimpleContainer(this.itemHandler.getSlots());
        for (int i = 0; i < itemHandler.getSlots(); i++) {
            inventory.setItem(i, this.itemHandler.getStackInSlot(i));
        }

        // --- ステップ2：これから検索に使うインベントリの中身を表示 ---
        System.out.println("[DEBUG] RecipeManagerに渡されるインベントリの中身:");
        System.out.println("  Slot 0 (LEFT_INPUT): " + inventory.getItem(0).getItem().toString() + " x" + inventory.getItem(0).getCount());
        System.out.println("  Slot 1 (MIDDLE_INPUT): " + inventory.getItem(1).getItem().toString() + " x" + inventory.getItem(1).getCount());
        System.out.println("  Slot 2 (TOP_OUTPUT): " + inventory.getItem(2).getItem().toString() + " x" + inventory.getItem(2).getCount());
        System.out.println("  Slot 3 (BOTTOM_OUTPUT): " + inventory.getItem(3).getItem().toString() + " x" + inventory.getItem(3).getCount());

        // --- ステップ3：レシピマネージャーに問い合わせ ---
        System.out.println("[DEBUG] RecipeManagerに「" + ChemicalReactionRecipe.Type.ID + "」タイプのレシピを問い合わせます...");
        Optional<ChemicalReactionRecipe> recipe = this.level.getRecipeManager().getRecipeFor(ChemicalReactionRecipe.Type.INSTANCE, inventory, this.level);

        // --- ステップ4：結果を報告 ---
        if (recipe.isPresent()) {
            System.out.println("[SUCCESS] レシピが見つかりました！ Recipe ID: " + recipe.get().getId());
        } else {
            System.out.println("[FAILURE] レシピが見つかりませんでした。");
        }
        System.out.println("=================================================");
        // ======================= デバッグコード ここまで =======================

        // 元々のreturn文は一切変更しません
        return recipe;
    }

    private boolean canInsertItemIntoOutputSlot(Item item) {
        return this.itemHandler.getStackInSlot(TOP_OUTPUT_SLOT).isEmpty() || this.itemHandler.getStackInSlot(TOP_OUTPUT_SLOT).is(item)
                && this.itemHandler.getStackInSlot(BOTTOM_OUTPUT_SLOT).isEmpty() || this.itemHandler.getStackInSlot(BOTTOM_OUTPUT_SLOT).is(item);
    }

    private boolean canInsertAmountIntoOutputSlot(int count) {
        return this.itemHandler.getStackInSlot(TOP_OUTPUT_SLOT).getCount() + count <= this.itemHandler.getStackInSlot(TOP_OUTPUT_SLOT).getMaxStackSize()
                && this.itemHandler.getStackInSlot(BOTTOM_OUTPUT_SLOT).getCount() + count <= this.itemHandler.getStackInSlot(BOTTOM_OUTPUT_SLOT).getMaxStackSize();


    }


    private void resetProgress() {
        progress = 0;
    }


    // レシピ検索のために、材料スロットの中身だけをコンテナに詰める


    // レシピに基づいてアイテムを生成する
    private void craftItem() {
        Optional<ChemicalReactionRecipe> recipe = getCurrentRecipe();
        ItemStack result1 = recipe.get().getResultItem(null);
        ItemStack result2 = recipe.get().getResultItem(null);
        this.itemHandler.extractItem(LEFT_INPUT_SLOT, 1, false);
        this.itemHandler.extractItem(MIDDLE_INPUT_SLOT, 1, false);

        this.itemHandler.setStackInSlot(TOP_OUTPUT_SLOT, new ItemStack(result1.getItem(),
                this.itemHandler.getStackInSlot(TOP_OUTPUT_SLOT).getCount() + result1.getCount()));

        this.itemHandler.setStackInSlot(BOTTOM_OUTPUT_SLOT, new ItemStack(result2.getItem(),
                this.itemHandler.getStackInSlot(BOTTOM_OUTPUT_SLOT).getCount() + result2.getCount()));

    }


}




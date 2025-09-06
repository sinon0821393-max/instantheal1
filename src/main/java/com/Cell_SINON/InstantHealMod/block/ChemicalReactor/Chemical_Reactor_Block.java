package com.Cell_SINON.InstantHealMod.block.ChemicalReactor;

import com.Cell_SINON.InstantHealMod.block.ChemicalReactor.ChemicalReactorBlockEntity;
import com.Cell_SINON.InstantHealMod.block.Electrolysis.ElectrolysisBlockEntity;
import com.Cell_SINON.InstantHealMod.regi.InstantHealModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

public class  Chemical_Reactor_Block extends BaseEntityBlock{

    // 1. ブロックの状態プロパティを、クラスの先頭で定義する
    public static final BooleanProperty DUMMY_BOOLEAN = BooleanProperty.create("dummy_boolean");



    // 2. コンストラクタは、この1つだけにする
    public Chemical_Reactor_Block(Properties pProperties) {
        super(pProperties);
    }

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 16, 16);



    // ... (コンストラクタ)

    // 2. getShapeメソッドをオーバーライドして、定義した形状を返す
    @Override
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return SHAPE;
    }
    // 2. このブロックがランダムティックを受け取ることを宣言するメソッド
    @Override
    public boolean isRandomlyTicking(BlockState pState) {
        return true; // 常にランダムティックを受け取るようにする
    }

    // 3. 実際にランダムティックが発生したときに呼び出されるメソッド
    @Override
    public void randomTick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom) {
        // ここにデバッグメッセージを書く！
        System.out.println("!!!!!!!!!! RANDOM TICK on " + pState.getBlock().toString() + " at " + pPos.toString() + " !!!!!!!!!!");
    }


    // 3. ブロックが持つ状態プロパティを、このメソッドで定義する
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(DUMMY_BOOLEAN);
    }


//    public Chemical_Reactor_Block(Properties pProperties) {
//        super(pProperties);
//    }

    /* ========== Block Entity Boilerplate (お決まりのコード) ========== */

    @Override
    public RenderShape getRenderShape(BlockState pState) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        // ここで ChemicalReactorBlockEntity を生成する
        return new ChemicalReactorBlockEntity(pPos, pState);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType) {
        if (pLevel.isClientSide()) {
            return null;
        }

        // 正しいBlockEntityの型と、そのtickメソッドを指定する
        return createTickerHelper(pBlockEntityType, InstantHealModEntities.CHEMICAL_REACTOR_BLOCK_ENTITY.get(),
                (pLevel1, pPos, pState1, pBlockEntity) -> pBlockEntity.tick(pLevel1, pPos, pState1));
    }


    /* ========== GUI Opening Logic ========== */

    @Override
    public InteractionResult use(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        if (!pLevel.isClientSide()) { // サーバーサイドでのみ処理を実行
            BlockEntity entity = pLevel.getBlockEntity(pPos);
            if(entity instanceof ChemicalReactorBlockEntity) {
                // NetworkHooks.openScreen を使うとGUIを開く処理を簡単に行える
                NetworkHooks.openScreen(((ServerPlayer)pPlayer), (ChemicalReactorBlockEntity)entity, pPos);
            } else {
                throw new IllegalStateException("Our Container provider is missing!");
            }
        }

        return InteractionResult.sidedSuccess(pLevel.isClientSide());
    }



    @Override
    public void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pIsMoving) {
        if (pState.getBlock() != pNewState.getBlock()) {
            BlockEntity blockEntity = pLevel.getBlockEntity(pPos);
//             BlockEntityが持つインベントリの中身をドロップさせる処理 (今回は省略)
             if (blockEntity instanceof ChemicalReactorBlockEntity) {
                 ((ChemicalReactorBlockEntity) blockEntity).drops();
             }
        }
        super.onRemove(pState, pLevel, pPos, pNewState, pIsMoving);
    }



    @Override
    public void onPlace(BlockState pState, Level pLevel, BlockPos pPos, BlockState pOldState, boolean pIsMoving) {
        super.onPlace(pState, pLevel, pPos, pOldState, pIsMoving); // 最初に親メソッドを必ず呼ぶ

        // サーバーサイドでのみチェックを行う
        if (!pLevel.isClientSide()) {
            System.out.println("--- 11111111111111111111111111111111111111111" + pPos.toString() + " ---");

            // この場所にBlockEntityが存在するかどうかを取得
            BlockEntity blockEntity = pLevel.getBlockEntity(pPos);

            if (blockEntity != null) {
                // BlockEntityが見つかった場合
                System.out.println(">>> 2222222222222222222222222");
                System.out.println(">>> TYPE: " + blockEntity.getType().toString());
            } else {
                // BlockEntityが見つからなかった場合 (nullだった場合)
                System.out.println(">>> 3333333333333333333333333333333333333333333333333333333.");
            }
            System.out.println("4444444444444444444444444444444444444444444444444444444444444");
        }
    }
    // 1. ランダムティックを受け取るための「プロパティ」を追加

}

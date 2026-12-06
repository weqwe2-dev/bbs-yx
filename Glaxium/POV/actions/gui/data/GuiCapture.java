package Glaxium.POV.actions.gui.data;

public final class GuiCapture {
   public final GuiSnapshot snapshot;
   public final AnvilSnapshot anvil;
   public final CreativeSnapshot creative;
   public final LoomSnapshot loom;
   public final StonecutterSnapshot stonecutter;
   public final EnchantmentSnapshot enchantment;
   public final BeaconSnapshot beacon;
   public final RecipeBookSnapshot recipeBook;
   public final MerchantSnapshot merchant;
   public final BookSnapshot book;
   public final MountSnapshot mount;
   public final GamemodeSnapshot gamemode;
   public final FurnaceSnapshot furnace;
   public final BrewingSnapshot brewing;

   public GuiCapture(
      GuiSnapshot var1,
      AnvilSnapshot var2,
      CreativeSnapshot var3,
      LoomSnapshot var4,
      StonecutterSnapshot var5,
      EnchantmentSnapshot var6,
      BeaconSnapshot var7,
      RecipeBookSnapshot var8,
      MerchantSnapshot var9,
      BookSnapshot var10,
      MountSnapshot var11,
      GamemodeSnapshot var12,
      FurnaceSnapshot var13,
      BrewingSnapshot var14
   ) {
      this.snapshot = var1;
      this.anvil = var2;
      this.creative = var3;
      this.loom = var4;
      this.stonecutter = var5;
      this.enchantment = var6;
      this.beacon = var7;
      this.recipeBook = var8;
      this.merchant = var9;
      this.book = var10;
      this.mount = var11;
      this.gamemode = var12;
      this.furnace = var13;
      this.brewing = var14;
   }
}

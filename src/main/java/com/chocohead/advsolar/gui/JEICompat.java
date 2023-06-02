package com.chocohead.advsolar.gui;

import com.chocohead.advsolar.AdvancedSolarPanels;
import com.chocohead.advsolar.IMolecularTransformerRecipeManager;
import com.chocohead.advsolar.tiles.TEs;
import ic2.api.recipe.IRecipeInput;
import ic2.api.recipe.MachineRecipe;
import ic2.core.block.ITeBlock;
import ic2.core.init.Localization;
import ic2.core.recipe.RecipeInputOreDict;
import ic2.jeiIntegration.recipe.machine.DynamicCategory;
import ic2.jeiIntegration.recipe.machine.IORecipeCategory;
import ic2.jeiIntegration.recipe.machine.IORecipeWrapper;
import ic2.jeiIntegration.recipe.machine.IRecipeWrapperGenerator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;

@JEIPlugin
public final class JEICompat implements IModPlugin
{
	public void register( IModRegistry registry )
	{
		registry.addRecipeClickArea( TransparentDynamicGUI.class, 23, 48, 10, 15, new String[]
		{ TEs.molecular_transformer.getName() } );
		this.addMachineRecipes( registry, new JEICompat.MolecularTransformerCategory( registry.getJeiHelpers().getGuiHelper() ), JEICompat.MolecularTransformerRecipeWrapper.RECIPE_WRAPPER );
	}

	@SuppressWarnings( "deprecation" )
	private < T > void addMachineRecipes( IModRegistry registry, IORecipeCategory< T > category, IRecipeWrapperGenerator< T > wrappergen )
	{
		registry.addRecipeCategories( category );
		registry.addRecipes( wrappergen.getRecipeList( category ), category.getUid() );
		registry.addRecipeCatalyst( category.getBlockStack(), new String[]
		{ category.getUid() } );
	}

	public static class CustomHeightDynamicCategory< T > extends DynamicCategory< T >
	{
		protected final int height;

		public CustomHeightDynamicCategory( ITeBlock block, T recipeManager, IGuiHelper guiHelper, int height )
		{
			super( block, recipeManager, guiHelper );
			this.height = height;
		}

		public int getHeight()
		{
			return this.height;
		}
	}

	protected static class MolecularTransformerCategory extends JEICompat.CustomHeightDynamicCategory< IMolecularTransformerRecipeManager >
	{
		public MolecularTransformerCategory( IGuiHelper guiHelper )
		{
			super( TEs.molecular_transformer, IMolecularTransformerRecipeManager.RECIPES, guiHelper, 63 );
		}

		protected int getProcessSpeed( String name )
		{
			return "progress".equals( name ) ? 50 : super.getProcessSpeed( name );
		}
	}

	protected static class MolecularTransformerRecipeWrapper extends IORecipeWrapper
	{
		public static final IRecipeWrapperGenerator< IMolecularTransformerRecipeManager > RECIPE_WRAPPER = new IRecipeWrapperGenerator< IMolecularTransformerRecipeManager >()
		{
			public List< IRecipeWrapper > getRecipeList( IORecipeCategory< IMolecularTransformerRecipeManager > category )
			{
				List< IRecipeWrapper > list = new ArrayList< IRecipeWrapper >();

				for( MachineRecipe< IMolecularTransformerRecipeManager.Input, ItemStack > machinerecipe : IMolecularTransformerRecipeManager.RECIPES.getRecipes() )
				{
					list.add( new JEICompat.MolecularTransformerRecipeWrapper( machinerecipe, category ) );
				}

				return list;
			}
		};
		protected final String input;
		protected final String output;
		protected final String totalEU;

		MolecularTransformerRecipeWrapper( MachineRecipe< IMolecularTransformerRecipeManager.Input, ItemStack > container, IORecipeCategory< ? > category )
		{
			super( ( ( IMolecularTransformerRecipeManager.Input ) container.getInput() ).input, Collections.singletonList( container.getOutput() ), category );
			IRecipeInput irecipeinput = ( ( IMolecularTransformerRecipeManager.Input ) container.getInput() ).input;
			String s;
			if( !irecipeinput.getInputs().isEmpty() )
			{
				s = ( ( ItemStack ) irecipeinput.getInputs().get( 0 ) ).getDisplayName();
			}
			else if( irecipeinput instanceof RecipeInputOreDict )
			{
				s = ( ( RecipeInputOreDict ) irecipeinput ).input;
			}
			else
			{
				AdvancedSolarPanels.log.warn( "Unexpected empty recipe input: " + irecipeinput + " (" + irecipeinput.getClass() + ')' );
				s = "Empty " + irecipeinput.getClass().getSimpleName();
			}

			this.input = Localization.translate( "advanced_solar_panels.gui.input" ) + ' ' + s;
			this.output = Localization.translate( "advanced_solar_panels.gui.output" ) + ' ' + ( ( ItemStack ) container.getOutput() ).getDisplayName();
			this.totalEU = String.format( "%s %,d %s", Localization.translate( "advanced_solar_panels.gui.energyPerOperation" ), ( ( IMolecularTransformerRecipeManager.Input ) container.getInput() ).totalEU, Localization.translate( "ic2.generic.text.EU" ) );
		}

		public void drawInfo( Minecraft minecraft, int recipeWidth, int recipeHeight, int mouseX, int mouseY )
		{
			int j = 5;
			minecraft.fontRenderer.drawSplitString( this.input, 42, j, recipeWidth - 42, 16777215 );
			j += minecraft.fontRenderer.getWordWrappedHeight( this.input, recipeWidth - 42 ) + 5;
			minecraft.fontRenderer.drawSplitString( this.output, 42, j, recipeWidth - 42, 16777215 );
			j += minecraft.fontRenderer.getWordWrappedHeight( this.output, recipeWidth - 42 ) + 5;
			minecraft.fontRenderer.drawString( this.totalEU, 42, j, 16777215 );
		}
	}
}

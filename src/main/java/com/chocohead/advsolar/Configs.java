package com.chocohead.advsolar;

import com.chocohead.advsolar.items.ItemArmourSolarHelmet;
import com.chocohead.advsolar.renders.PrettyMolecularTransformerTESR;
import com.chocohead.advsolar.tiles.TileEntityAdvancedSolar;
import com.chocohead.advsolar.tiles.TileEntityHybridSolar;
import com.chocohead.advsolar.tiles.TileEntityQuantumGenerator;
import com.chocohead.advsolar.tiles.TileEntityQuantumSolar;
import com.chocohead.advsolar.tiles.TileEntitySolarPanel;
import com.chocohead.advsolar.tiles.TileEntityUltimateHybridSolar;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import net.minecraftforge.common.config.Configuration;
import org.apache.commons.io.IOUtils;

final class Configs
{
	static boolean hardRecipes;
	static boolean easyASPRecipe;
	static boolean canCraftDoubleSlabs;
	static boolean canCraftMT;
	static boolean canCraftASP;
	static boolean canCraftHSP;
	static boolean canCraftUHSP;
	static boolean canCraftQSP;
	static boolean canCraftASH;
	static boolean canCraftHSH;
	static boolean canCraftUHSH;
	private static final String NEW_LINE = System.getProperty( "line.separator" );
	static MTRecipe[] MTRecipes;

	static void loadConfig( File config, boolean client )
	{
		AdvancedSolarPanels.log.info( "Loading ASP Config from " + config.getAbsolutePath() );
		loadNormalConfig( config, client );

		try
		{
			loadMolecularTransformerConfig( config.getParentFile(), config.getName() );
		}
		catch( ParseException parseexception )
		{
			MolecularTransformerRecipeManager.showError( "Error reading Molecular Transformer recipes file:" + NEW_LINE + parseexception.toString() );
		}

	}

	private static void loadNormalConfig( File configFile, boolean client )
	{
		Configuration configuration = new Configuration( configFile );

		try
		{
			configuration.load();
			TileEntityAdvancedSolar.settings = new TileEntitySolarPanel.SolarConfig( configuration.get( "solars", "AdvancedSPGenDay", 8 ).getInt( 8 ), configuration.get( "solars", "AdvancedSPGenNight", 1 ).getInt( 1 ), configuration.get( "solars", "AdvancedSPStorage", 32000 ).getInt( 32000 ), configuration.get( "solars", "AdvancedSPTier", 1 ).getInt( 1 ) );
			TileEntityHybridSolar.settings = new TileEntitySolarPanel.SolarConfig( configuration.get( "solars", "HybrydSPGenDay", 64 ).getInt( 64 ), configuration.get( "solars", "HybrydSPGenNight", 8 ).getInt( 8 ), configuration.get( "solars", "HybrydSPStorage", 100000 ).getInt( 100000 ), configuration.get( "solars", "HybrydSPTier", 2 ).getInt( 2 ) );
			TileEntityUltimateHybridSolar.settings = new TileEntitySolarPanel.SolarConfig( configuration.get( "solars", "UltimateHSPGenDay", 512 ).getInt( 512 ), configuration.get( "solars", "UltimateHSPGenNight", 64 ).getInt( 64 ), configuration.get( "solars", "UltimateHSPStorage", 1000000 ).getInt( 1000000 ), configuration.get( "solars", "UltimateHSPTier", 3 ).getInt( 3 ) );
			TileEntityQuantumSolar.settings = new TileEntitySolarPanel.SolarConfig( configuration.get( "solars", "QuantumSPGenDay", 4096 ).getInt( 4096 ), configuration.get( "solars", "QuantumSPGenNight", 2048 ).getInt( 2048 ), configuration.get( "solars", "QuantumSPStorage", 10000000 ).getInt( 10000000 ), configuration.get( "solars", "QuantumSPTier", 5 ).getInt( 5 ) );
			TileEntityQuantumGenerator.settings = new TileEntityQuantumGenerator.QuantumGeneratorConfig( configuration.get( "quantum generator", "quantumGeneratorDefaultProduction", 512 ).getInt( 512 ), configuration.get( "quantum generator", "quantumGeneratorDefaultTier", 3 ).getInt( 3 ) );
			if( client )
			{
				PrettyMolecularTransformerTESR.drawActiveCore = configuration.get( "general", "Draw Molecular Transformer active animation", false ).getBoolean( false );
			}

			ItemArmourSolarHelmet.chargeWholeInventory = configuration.get( "general", "Should solar helmets charge armour only?", true ).getBoolean( true );
			hardRecipes = configuration.get( "recipes settings", "Enable hard recipes", true ).getBoolean( true );
			easyASPRecipe = configuration.get( "recipes settings", "Enable simple Advanced Solar Panel recipe", false ).getBoolean( false );
			canCraftDoubleSlabs = !configuration.get( "recipes settings", "Disable Double-Slab recipe", false ).getBoolean( false );
			canCraftMT = !configuration.get( "recipes settings", "Disable Molecular Transformer recipe", false ).getBoolean( false );
			canCraftASP = !configuration.get( "recipes settings", "Disable Advanced Solar Panel recipe", false ).getBoolean( false );
			canCraftASH = !configuration.get( "recipes settings", "Disable Advanced Solar Helmet recipe", false ).getBoolean( false );
			canCraftHSP = !configuration.get( "recipes settings", "Disable Hybrid Solar Panel recipe", false ).getBoolean( false );
			canCraftHSH = !configuration.get( "recipes settings", "Disable Hybrid Solar Helmet recipe", false ).getBoolean( false );
			canCraftUHSP = !configuration.get( "recipes settings", "Disable Ultimate Solar Panel recipe", false ).getBoolean( false );
			canCraftUHSH = !configuration.get( "recipes settings", "Disable Ultimate Solar Helmet recipe", false ).getBoolean( false );
			canCraftQSP = !configuration.get( "recipes settings", "Disable QuantumSolarPanel recipe", false ).getBoolean( false );
		}
		catch( Exception exception )
		{
			AdvancedSolarPanels.log.fatal( "Fatal error reading config file.", exception );
			throw new RuntimeException( exception );
		}
		finally
		{
			if( configuration.hasChanged() )
			{
				configuration.save();
			}

		}

	}

	private static void loadMolecularTransformerConfig( File configFolder, String configFile ) throws ParseException
	{
		int i = configFile.lastIndexOf( 46 );
		File file1 = new File( configFolder, configFile.substring( 0, i ) + "_MTRecipes" + configFile.substring( i ) );
		AdvancedSolarPanels.log.info( "Loading MT Recipes from " + file1.getAbsolutePath() );
		if( !file1.exists() )
		{
			fillDefault( file1 );
		}

		FileInputStream fileinputstream = null;
		BufferedReader bufferedreader = null;
		List< MTRecipe > list = new ArrayList<>( 20 );

		try
		{
			fileinputstream = new FileInputStream( file1 );
			bufferedreader = new BufferedReader( new InputStreamReader( fileinputstream ) );
			int j = 0;

			String s;
			while( ( s = bufferedreader.readLine() ) != null )
			{
				++j;
				s = s.trim();
				if( !s.startsWith( "#" ) && !s.isEmpty() )
				{
					if( s.startsWith( "version=" ) )
					{
						String s1 = s.substring( s.indexOf( 61 ) + 1 );
						if( !"2.0".equals( s1 ) )
						{
							throw new ParseException( "Advanced Solars expected a file version of 2.0, but the config is " + s1, s.indexOf( 61 ) + 1 );
						}
					}
					else
					{
						MTRecipe mtrecipe = new MTRecipe( j, s );
						if( mtrecipe.isValid() )
						{
							list.add( mtrecipe );
						}
						else
						{
							AdvancedSolarPanels.log.warn( "Skipping line {} as it is has the wrong format (expected length 3, found {})", j, mtrecipe.parts.length );
						}
					}
				}
			}
		}
		catch( IOException ioexception )
		{
			AdvancedSolarPanels.log.fatal( "RIP MT Config!", ioexception );
			throw new RuntimeException( "Fatal error reading Molecular Transformer recipe file", ioexception );
		}
		finally
		{
			IOUtils.closeQuietly( bufferedreader );
			IOUtils.closeQuietly( fileinputstream );
		}

		MTRecipes = list.toArray( new MTRecipe[ list.size() ] );
	}

	private static void fillDefault( File config )
	{
		FileOutputStream fileoutputstream = null;
		BufferedWriter bufferedwriter = null;

		try
		{
			config.createNewFile();
			fileoutputstream = new FileOutputStream( config );
			bufferedwriter = new BufferedWriter( new OutputStreamWriter( fileoutputstream ) );
			write( bufferedwriter, "##################################################################################################" );
			write( bufferedwriter, "#                        AdvancedSolarPanels Molecular Transformer Recipes                       #" );
			write( bufferedwriter, "##################################################################################################" );
			write( bufferedwriter, "# Format of recipe: \"inputItem*stackSize;outputItem*outputStackSize;energy\"                      #" );
			write( bufferedwriter, "# InputItem (and outputItem) format:                                                             #" );
			write( bufferedwriter, "# \"OreDict:forgeOreDictName\" or \"minecraft:item_name@meta\" or \"modID:item_name@meta\"             #" );
			write( bufferedwriter, "# New line = new recipe.                                                                         #" );
			write( bufferedwriter, "# Add \"#\" before line to skip parsing line/recipe                                                #" );
			write( bufferedwriter, "##################################################################################################" );
			bufferedwriter.write( "version=2.0" + NEW_LINE );
			write( bufferedwriter, "##################################################################################################" );
			write( bufferedwriter, "minecraft:skull@1; minecraft:nether_star; 250000000" );
			write( bufferedwriter, "minecraft:iron_ingot@*; ic2:misc_resource#iridium_ore; 9000000" );
			write( bufferedwriter, "minecraft:netherrack@*; minecraft:gunpowder*2; 70000" );
			write( bufferedwriter, "minecraft:sand@*; minecraft:gravel; 50000" );
			write( bufferedwriter, "minecraft:dirt@*; minecraft:clay; 50000" );
			write( bufferedwriter, "minecraft:coal@1; minecraft:coal@0; 60000" );
			write( bufferedwriter, "minecraft:glowstone_dust@*; advanced_solar_panels:crafting@1; 1000000" );
			write( bufferedwriter, "minecraft:glowstone@*; advanced_solar_panels:crafting@0; 9000000" );
			write( bufferedwriter, "minecraft:wool@4; minecraft:glowstone; 500000" );
			write( bufferedwriter, "minecraft:wool@11; minecraft:lapis_block; 500000" );
			write( bufferedwriter, "minecraft:wool@14; minecraft:redstone_block; 500000" );
			write( bufferedwriter, "minecraft:dye@4; OreDict:gemSapphire; 5000000" );
			write( bufferedwriter, "minecraft:redstone@*; OreDict:gemRuby; 5000000" );
			write( bufferedwriter, "minecraft:coal@0; ic2:crafting#industrial_diamond; 9000000" );
			write( bufferedwriter, "ic2:crafting#industrial_diamond; minecraft:diamond; 1000000" );
			write( bufferedwriter, "OreDict:dustTitanium; OreDict:dustChrome; 500000" );
			write( bufferedwriter, "OreDict:ingotTitanium; OreDict:ingotChrome; 500000" );
			write( bufferedwriter, "OreDict:gemNetherQuartz; OreDict:gemCertusQuartz; 500000" );
			write( bufferedwriter, "OreDict:ingotCopper; OreDict:ingotNickel; 300000" );
			write( bufferedwriter, "OreDict:ingotTin; OreDict:ingotSilver; 500000" );
			write( bufferedwriter, "OreDict:ingotSilver; OreDict:ingotGold; 500000" );
			write( bufferedwriter, "OreDict:ingotGold; OreDict:ingotPlatinum; 9000000" );
		}
		catch( IOException ioexception )
		{
			AdvancedSolarPanels.log.fatal( "RIP MT Config!", ioexception );
			throw new RuntimeException( "Fatal error writing Molecular Transformer recipe file", ioexception );
		}
		finally
		{
			IOUtils.closeQuietly( bufferedwriter );
			IOUtils.closeQuietly( fileoutputstream );
		}

	}

	private static void write( BufferedWriter writer, String line ) throws IOException
	{
		writer.write( line );
		writer.newLine();
	}
}

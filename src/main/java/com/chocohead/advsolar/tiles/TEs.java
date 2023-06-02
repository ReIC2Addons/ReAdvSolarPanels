package com.chocohead.advsolar.tiles;

import ic2.core.block.ITeBlock;
import ic2.core.block.TileEntityBlock;
import ic2.core.ref.TeBlock;
import ic2.core.ref.TeBlock.DefaultDrop;
import ic2.core.ref.TeBlock.HarvestTool;
import ic2.core.util.Util;
import java.util.Set;
import net.minecraft.item.EnumRarity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.registry.GameRegistry;

public enum TEs implements ITeBlock
{
	molecular_transformer( TileEntityMolecularAssembler.class, 0, EnumRarity.RARE ),
	quantum_generator( TileEntityQuantumGenerator.class, 1, EnumRarity.EPIC ),
	advanced_solar_panel( TileEntityAdvancedSolar.class, 2 ),
	hybrid_solar_panel( TileEntityHybridSolar.class, 3, EnumRarity.RARE ),
	ultimate_solar_panel( TileEntityUltimateHybridSolar.class, 4, EnumRarity.EPIC ),
	quantum_solar_panel( TileEntityQuantumSolar.class, 5, EnumRarity.EPIC );

	private final Class< ? extends TileEntityBlock > teClass;
	private final int itemMeta;
	private final EnumRarity rarity;
	private TileEntityBlock dummyTe;
	private static final TEs[] VALUES = values();
	public static final ResourceLocation IDENTITY = new ResourceLocation( "advanced_solar_panels", "machines" );

	private TEs( Class< ? extends TileEntityBlock > teClass, int itemMeta )
	{
		this( teClass, itemMeta, EnumRarity.UNCOMMON );
	}

	@SuppressWarnings( "deprecation" )
	private TEs( Class< ? extends TileEntityBlock > teClass, int itemMeta, EnumRarity rarity )
	{
		this.teClass = teClass;
		this.itemMeta = itemMeta;
		this.rarity = rarity;
		GameRegistry.registerTileEntity( teClass, "advanced_solar_panels:" + this.getName() );
	}

	public boolean hasItem()
	{
		return true;
	}

	public String getName()
	{
		return this.name();
	}

	public int getId()
	{
		return this.itemMeta;
	}

	public ResourceLocation getIdentifier()
	{
		return IDENTITY;
	}

	public Class< ? extends TileEntityBlock > getTeClass()
	{
		return this.teClass;
	}

	public boolean hasActive()
	{
		return this == quantum_generator;
	}

	public float getHardness()
	{
		return 3.0F;
	}

	public float getExplosionResistance()
	{
		return 15.0F;
	}

	public TeBlock.HarvestTool getHarvestTool()
	{
		return HarvestTool.Pickaxe;
	}

	public TeBlock.DefaultDrop getDefaultDrop()
	{
		return DefaultDrop.Self;
	}

	public boolean allowWrenchRotating()
	{
		return false;
	}

	public Set< EnumFacing > getSupportedFacings()
	{
		return Util.horizontalFacings;
	}

	public EnumRarity getRarity()
	{
		return this.rarity;
	}

	@SuppressWarnings( "deprecation" )
	public static void buildDummies()
	{
		ModContainer modcontainer = Loader.instance().activeModContainer();
		if( modcontainer != null && "advanced_solar_panels".equals( modcontainer.getModId() ) )
		{
			for( TEs tes : VALUES )
			{
				if( tes.teClass != null )
				{
					try
					{
						tes.dummyTe = ( TileEntityBlock ) tes.teClass.newInstance();
					}
					catch( Exception exception )
					{
						if( Util.inDev() )
						{
							exception.printStackTrace();
						}
					}
				}
			}

		}
		else
		{
			throw new IllegalAccessError( "Don't mess with this please." );
		}
	}

	public TileEntityBlock getDummyTe()
	{
		return this.dummyTe;
	}
}

package com.chocohead.advsolar.renders;

import com.chocohead.advsolar.AdvancedSolarPanels;
import com.chocohead.advsolar.tiles.TileEntityMolecularAssembler;
import gnu.trove.map.TObjectIntMap;
import gnu.trove.map.hash.TObjectIntHashMap;
import java.awt.Color;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.Serializable;
import java.util.Arrays;
import java.util.List;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.EnumSkyBlock;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

@SideOnly( Side.CLIENT )
public class PrettyMolecularTransformerTESR extends TileEntitySpecialRenderer< TileEntityMolecularAssembler >
{
	private static final ResourceLocation transfTextloc = new ResourceLocation( "advanced_solar_panels", "textures/models/textureMolecularTransformer.png" );
	private static final ResourceLocation plazmaTextloc = new ResourceLocation( "advanced_solar_panels", "textures/models/plazma.png" );
	private static final ResourceLocation particlesTextloc = new ResourceLocation( "advanced_solar_panels", "textures/models/particles.png" );
	public static final PrettyMolecularTransformerModel model = new PrettyMolecularTransformerModel();
	private static final TObjectIntMap< List< Serializable > > textureSizeCache = new TObjectIntHashMap< List< Serializable > >();
	private static final IResourceManager resources = Minecraft.getMinecraft().getResourceManager();
	public static boolean drawActiveCore = false;
	public int ticker;

	public static int getTextureSize( String s, int dv )
	{
		if( textureSizeCache.containsKey( Arrays.asList( s, dv ) ) )
		{
			return textureSizeCache.get( Arrays.asList( s, dv ) );
		}
		else
		{
			try
			{
				InputStream inputstream = resources.getResource( new ResourceLocation( "advanced_solar_panels", s ) ).getInputStream();
				if( inputstream == null )
				{
					throw new FileNotFoundException( "Image not found: " + s );
				}
				else
				{
					int i = ImageIO.read( inputstream ).getWidth() / dv;
					textureSizeCache.put( Arrays.asList( s, dv ), i );
					return i;
				}
			}
			catch( Exception exception )
			{
				AdvancedSolarPanels.log.error( "Error getting size of texture " + s + " (" + dv + ')', exception );
				return 16;
			}
		}
	}

	public void renderCore( TileEntity te, double x, double y, double z )
	{
		++this.ticker;
		if( this.ticker > 160 )
		{
			this.ticker = 0;
		}

		int i = getTextureSize( plazmaTextloc.getResourcePath(), 64 );
		int j = getTextureSize( particlesTextloc.getResourcePath(), 32 );
		float f = ActiveRenderInfo.getRotationX();
		float f1 = ActiveRenderInfo.getRotationXZ();
		float f2 = ActiveRenderInfo.getRotationZ();
		float f3 = ActiveRenderInfo.getRotationYZ();
		float f4 = ActiveRenderInfo.getRotationXY();
		float f5 = 0.35F;
		float f6 = ( float ) x + 0.5F;
		float f7 = ( float ) y + 0.5F;
		float f8 = ( float ) z + 0.5F;
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder bufferbuilder = tessellator.getBuffer();
		Color color = new Color( 12648447 );
		GL11.glPushMatrix();
		GL11.glDepthMask( false );
		GL11.glEnable( 3042 );
		GL11.glBlendFunc( 770, 1 );
		this.bindTexture( plazmaTextloc );
		int k = this.ticker % 16;
		float f9 = ( float ) ( i * 4 );
		float f10 = ( float ) i - 0.01F;
		float f11 = ( ( float ) ( k % 4 * i ) + 0.0F ) / f9;
		float f12 = ( ( float ) ( k % 4 * i ) + f10 ) / f9;
		float f13 = ( ( float ) ( k / 4 * i ) + 0.0F ) / f9;
		float f14 = ( ( float ) ( k / 4 * i ) + f10 ) / f9;
		bufferbuilder.begin( 7, DefaultVertexFormats.BLOCK );
		GL11.glColor4f( ( float ) color.getRed() / 255.0F, ( float ) color.getGreen() / 255.0F, ( float ) color.getBlue() / 255.0F, 1.0F );
		bufferbuilder.pos( ( double ) ( f6 - f * f5 - f3 * f5 ), ( double ) ( f7 - f1 * f5 ), ( double ) ( f8 - f2 * f5 - f4 * f5 ) ).tex( ( double ) f12, ( double ) f14 ).endVertex();
		bufferbuilder.pos( ( double ) ( f6 - f * f5 + f3 * f5 ), ( double ) ( f7 + f1 * f5 ), ( double ) ( f8 - f2 * f5 + f4 * f5 ) ).tex( ( double ) f12, ( double ) f13 ).endVertex();
		bufferbuilder.pos( ( double ) ( f6 + f * f5 + f3 * f5 ), ( double ) ( f7 + f1 * f5 ), ( double ) ( f8 + f2 * f5 + f4 * f5 ) ).tex( ( double ) f11, ( double ) f13 ).endVertex();
		bufferbuilder.pos( ( double ) ( f6 + f * f5 - f3 * f5 ), ( double ) ( f7 - f1 * f5 ), ( double ) ( f8 + f2 * f5 - f4 * f5 ) ).tex( ( double ) f11, ( double ) f14 ).endVertex();
		tessellator.draw();
		GL11.glDisable( 3042 );
		GL11.glDepthMask( true );
		GL11.glPopMatrix();
		GL11.glPushMatrix();
		GL11.glDepthMask( false );
		GL11.glEnable( 3042 );
		GL11.glBlendFunc( 770, 1 );
		this.bindTexture( particlesTextloc );
		k += 24;
		float f15 = ( float ) ( j * 8 );
		f10 = ( float ) j - 0.01F;
		f11 = ( ( float ) ( k % 8 * j ) + 0.0F ) / f15;
		f12 = ( ( float ) ( k % 8 * j ) + f10 ) / f15;
		f13 = ( ( float ) ( k / 8 * j ) + 0.0F ) / f15;
		f14 = ( ( float ) ( k / 8 * j ) + f10 ) / f15;
		f5 = 0.4F + MathHelper.sin( ( float ) this.ticker / 10.0F ) * 0.1F;
		bufferbuilder.begin( 7, DefaultVertexFormats.BLOCK );
		GlStateManager.disableLighting();
		bufferbuilder.pos( ( double ) ( f6 - f * f5 - f3 * f5 ), ( double ) ( f7 - f1 * f5 ), ( double ) ( f8 - f2 * f5 - f4 * f5 ) ).tex( ( double ) f12, ( double ) f14 ).color( 255, 255, 255, 255 ).endVertex();
		bufferbuilder.pos( ( double ) ( f6 - f * f5 + f3 * f5 ), ( double ) ( f7 + f1 * f5 ), ( double ) ( f8 - f2 * f5 + f4 * f5 ) ).tex( ( double ) f12, ( double ) f13 ).color( 255, 255, 255, 255 ).endVertex();
		bufferbuilder.pos( ( double ) ( f6 + f * f5 + f3 * f5 ), ( double ) ( f7 + f1 * f5 ), ( double ) ( f8 + f2 * f5 + f4 * f5 ) ).tex( ( double ) f11, ( double ) f13 ).color( 255, 255, 255, 255 ).endVertex();
		bufferbuilder.pos( ( double ) ( f6 + f * f5 - f3 * f5 ), ( double ) ( f7 - f1 * f5 ), ( double ) ( f8 + f2 * f5 - f4 * f5 ) ).tex( ( double ) f11, ( double ) f14 ).color( 255, 255, 255, 255 ).endVertex();
		GlStateManager.enableLighting();
		tessellator.draw();
		GL11.glDisable( 3042 );
		GL11.glDepthMask( true );
		GL11.glPopMatrix();
	}

	protected int getTileLighting( TileEntity tile, int lightValue )
	{
		if( tile != null && tile.hasWorld() )
		{
			return tile.getWorld().getCombinedLight( tile.getPos(), lightValue );
		}
		else
		{
			int i = EnumSkyBlock.BLOCK.defaultLightValue;
			if( i < lightValue )
			{
				i = lightValue;
			}

			return EnumSkyBlock.SKY.defaultLightValue << 20 | i << 4;
		}
	}

	public void render( TileEntityMolecularAssembler tileTransformer, double x, double y, double z, float partialTicks, int destroyStage, float alpha )
	{
		GlStateManager.pushMatrix();
		GlStateManager.translate( ( float ) x + 0.5F, ( float ) y + 1.5F, ( float ) z + 0.5F );
		if( destroyStage >= 0 )
		{
			this.bindTexture( DESTROY_STAGES[ destroyStage ] );
			GlStateManager.matrixMode( 5890 );
			GlStateManager.pushMatrix();
			GlStateManager.scale( 4.0F, 4.0F, 1.0F );
			GlStateManager.translate( 0.0625F, 0.0625F, 0.0625F );
			GlStateManager.matrixMode( 5888 );
		}

		GlStateManager.pushMatrix();
		GlStateManager.rotate( 180.0F, 0.0F, 0.0F, 1.0F );
		this.bindTexture( transfTextloc );
		model.render( ( Entity ) null, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F );
		GlStateManager.popMatrix();
		if( destroyStage >= 0 )
		{
			GlStateManager.matrixMode( 5890 );
			GlStateManager.popMatrix();
			GlStateManager.matrixMode( 5888 );
		}

		GlStateManager.popMatrix();
		if( tileTransformer != null && drawActiveCore && tileTransformer.getActive() )
		{
			GL11.glPushMatrix();
			GlStateManager.pushAttrib();
			this.renderCore( tileTransformer, x, y, z );
			GlStateManager.popAttrib();
			GL11.glPopMatrix();
		}

	}
}

package com.lord.MazeMod;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.client.IModGuiFactory;
import net.minecraftforge.fml.client.config.GuiConfig;
import net.minecraftforge.common.config.ConfigElement;
public class MazeModGuiFactory implements IModGuiFactory {
 public void initialize(Minecraft mc){}
 public boolean hasConfigGui(){return true;}
 public GuiScreen createConfigGui(GuiScreen parent){return new GuiConfig(parent,new ConfigElement(MazeMod.config.getCategory("general")).getChildElements(),MazeMod.MODID,true,true,net.minecraft.client.resources.I18n.format("mazemod.config.title"));}
 public Set<RuntimeOptionCategoryElement> runtimeGuiCategories(){return Collections.emptySet();}
}

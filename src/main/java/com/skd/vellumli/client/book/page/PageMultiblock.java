package com.skd.vellumli.client.book.page;

import net.minecraft.client.gui.GuiGraphics;

import com.skd.vellumli.client.book.gui.GuiBook;
import com.skd.vellumli.client.book.page.abstr.PageWithText;

public class PageMultiblock extends PageWithText {

	String name;

	// No 3D preview: Vellumli renders only the page title and text for multiblock pages.
	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float pticks) {
		if (name != null && !name.isEmpty()) {
			parent.drawCenteredStringNoShadow(graphics, i18n(name), GuiBook.PAGE_WIDTH / 2, 0, book.headerColor);
			GuiBook.drawSeparator(graphics, book, 0, 12);
		}

		super.render(graphics, mouseX, mouseY, pticks);
	}

	@Override
	public int getTextHeight() {
		return name != null && !name.isEmpty() ? 22 : 0;
	}

}

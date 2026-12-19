package com.skd.vellumli.common.book;

import com.google.common.base.Suppliers;
import com.google.gson.JsonObject;

import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.Level;

import com.skd.vellumli.api.VellumliAPI;
import com.skd.vellumli.api.VellumliConfigAccess;
import com.skd.vellumli.client.base.ClientAdvancements;
import com.skd.vellumli.client.book.*;
import com.skd.vellumli.common.base.VellumliConfig;
import com.skd.vellumli.common.base.VellumliSounds;
import com.skd.vellumli.common.util.ItemStackUtil;
import com.skd.vellumli.common.util.SerializationUtil;
import com.skd.vellumli.xplat.XplatModContainer;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class Book {

	private static final String[] ORDINAL_SUFFIXES = new String[] { "th", "st", "nd", "rd", "th", "th", "th", "th", "th", "th" };
	private static final Identifier DEFAULT_MODEL = Identifier.fromNamespaceAndPath(VellumliAPI.MOD_ID, "book_brown");
	private static final Identifier DEFAULT_BOOK_TEXTURE = Identifier.fromNamespaceAndPath(VellumliAPI.MOD_ID, "textures/gui/book_brown.png");
	private static final Identifier DEFAULT_FILLER_TEXTURE = Identifier.fromNamespaceAndPath(VellumliAPI.MOD_ID, "textures/gui/page_filler.png");
	private static final Identifier DEFAULT_CRAFTING_TEXTURE = Identifier.fromNamespaceAndPath(VellumliAPI.MOD_ID, "textures/gui/crafting.png");

	private static final Map<String, String> DEFAULT_MACROS = Util.make(() -> {
		Map<String, String> ret = new HashMap<>();
		ret.put("$(list", "$(li"); //  The lack of ) is intended
		ret.put("/$", "$()");
		ret.put("<br>", "$(br)");

		ret.put("$(item)", "$(#b0b)");
		ret.put("$(thing)", "$(#490)");
		return ret;
	});

	private BookContents contents;

	private boolean wasUpdated = false;

	public final XplatModContainer owner;
	public final Identifier id;
	private final Supplier<@Nullable ItemStackTemplate> bookItem;

	public final int textColor;
	public final int headerColor;
	public final int nameplateColor;
	public final int linkColor;
	public final int linkHoverColor;
	public final int progressBarColor;
	public final int progressBarBackground;

	public final boolean isExternal;

	/**
	 * Data folder the book.json came from: {@link BookRegistry#BOOKS_LOCATION} or
	 * {@link BookRegistry#PATCHOULI_BOOKS_LOCATION}. Content is read from the same folder.
	 */
	public final String sourceFolder;

	// JSON Loaded properties

	public final String name;
	public final String landingText;

	public final Identifier bookTexture;
	public final Identifier fillerTexture;
	public final Identifier craftingTexture;

	public final Identifier model;

	public final boolean useBlockyFont;

	public final Identifier openSound;
	public final Identifier flipSound;

	public final boolean showProgress;

	public final String indexIconRaw;

	public final String version;
	public final String subtitle;

	@Nullable public final Identifier creativeTab;

	@Nullable public final Identifier advancementsTab;

	public final boolean noBook;

	public final boolean showToasts;

	public final boolean pauseGame;

	public final boolean isPamphlet;

	public final boolean i18n;
	@Nullable public final VellumliConfigAccess.TextOverflowMode overflowMode;

	public final Map<String, String> macros = new HashMap<>();

	private static int parseColor(JsonObject root, String key, String defaultColor) {
		return parseColor(GsonHelper.getAsString(root, key, defaultColor));
	}

	private static int parseColor(String value) {
		return 0xFF000000 | Integer.parseInt(value, 16);
	}

	public Book(JsonObject root, XplatModContainer owner, Identifier id, boolean external) {
		this(root, owner, id, external, BookRegistry.BOOKS_LOCATION);
	}

	public Book(JsonObject root, XplatModContainer owner, Identifier id, boolean external, String sourceFolder) {
		this.name = GsonHelper.getAsString(root, "name");
		this.landingText = GsonHelper.getAsString(root, "landing_text", "vellumli.gui.lexicon.landing_info");
		this.bookTexture = PatchouliCompat.normalize(SerializationUtil.getAsIdentifier(root, "book_texture", DEFAULT_BOOK_TEXTURE));
		this.fillerTexture = PatchouliCompat.normalize(SerializationUtil.getAsIdentifier(root, "filler_texture", DEFAULT_FILLER_TEXTURE));
		this.craftingTexture = PatchouliCompat.normalize(SerializationUtil.getAsIdentifier(root, "crafting_texture", DEFAULT_CRAFTING_TEXTURE));
		this.model = PatchouliCompat.normalize(SerializationUtil.getAsIdentifier(root, "model", DEFAULT_MODEL));
		this.useBlockyFont = GsonHelper.getAsBoolean(root, "use_blocky_font", false);

		this.owner = owner;
		this.id = id;
		this.isExternal = external;
		this.sourceFolder = sourceFolder;
		this.textColor = parseColor(root, "text_color", "000000");
		this.headerColor = parseColor(root, "header_color", "333333");
		this.nameplateColor = parseColor(root, "nameplate_color", "FFDD00");
		this.linkColor = parseColor(root, "link_color", "0000EE");
		this.linkHoverColor = parseColor(root, "link_hover_color", "8800EE");
		this.progressBarColor = parseColor(root, "progress_bar_color", "FFFF55");
		this.progressBarBackground = parseColor(root, "progress_bar_background", "DDDDDD");
		this.openSound = PatchouliCompat.normalize(SerializationUtil.getAsIdentifier(root, "open_sound", VellumliSounds.BOOK_OPEN.identifier()));
		this.flipSound = PatchouliCompat.normalize(SerializationUtil.getAsIdentifier(root, "flip_sound", VellumliSounds.BOOK_FLIP.identifier()));
		this.showProgress = GsonHelper.getAsBoolean(root, "show_progress", true);
		this.indexIconRaw = GsonHelper.getAsString(root, "index_icon", "");
		this.version = GsonHelper.getAsString(root, "version", "0");
		this.subtitle = GsonHelper.getAsString(root, "subtitle", "");
		this.creativeTab = SerializationUtil.getAsIdentifier(root, "creative_tab", null);
		this.advancementsTab = SerializationUtil.getAsIdentifier(root, "advancements_tab", null);
		this.noBook = GsonHelper.getAsBoolean(root, "dont_generate_book", false);
		this.showToasts = GsonHelper.getAsBoolean(root, "show_toasts", true);
		this.pauseGame = GsonHelper.getAsBoolean(root, "pause_game", false);
		this.isPamphlet = GsonHelper.getAsBoolean(root, "pamphlet", false);
		this.i18n = GsonHelper.getAsBoolean(root, "i18n", false);
		this.overflowMode = SerializationUtil.getAsEnum(root, "text_overflow_mode", VellumliConfigAccess.TextOverflowMode.class, null);

		boolean useResourcePack = GsonHelper.getAsBoolean(root, "use_resource_pack", false);
		if (!this.isExternal && !useResourcePack) {
			String message = "Book %s has use_resource_pack set to false. ".formatted(this.id)
					+ "This behaviour was removed in 1.20. "
					+ "The book author should enable this flag and move all book contents clientside to /assets/, "
					+ "leaving the book.json in /data/. See https://vazkiimods.github.io/Patchouli/docs/upgrading/upgrade-guide-120 for details.";
			throw new IllegalArgumentException(message);
		}

		// Check legacy extensions flag
		Identifier extensionTargetID = SerializationUtil.getAsIdentifier(root, "extend", null);
		if (extensionTargetID != null) {
			String message = "Book %s is declared to extend %s. ".formatted(this.id, extensionTargetID)
					+ "This behaviour was removed in 1.20. "
					+ "The author should simply ship the extra content they want to add or override in a resource pack.";
			throw new IllegalArgumentException(message);
		}

		var customBookItem = GsonHelper.getAsString(root, "custom_book_item", "");
		if (noBook) {
			// Need lazy parsing for mods that load after Patchouli, as parser looks up item and components
			// in registries; wrap in try-catch in case of faulty item definition
			bookItem = Suppliers.memoize(() -> {
				try {
					return ItemStackUtil.deserializeStack(customBookItem, VanillaRegistries.createWorldLookup());
				} catch (Exception e) {
					VellumliAPI.LOGGER.warn("Failed to parse item \"{}\" for book {} defined by mod {}, skipping",
							customBookItem, id, owner.getId(), e);
					return null;
				}
			});
		} else {
			bookItem = Suppliers.memoize(() -> VellumliAPI.get().getBookStackTemplate(id));
		}

		macros.putAll(DEFAULT_MACROS);
		for (var e : GsonHelper.getAsJsonObject(root, "macros", new JsonObject()).entrySet()) {
			macros.put(e.getKey(), GsonHelper.convertToString(e.getValue(), "macro value"));
		}
	}

	public ItemStack getBookItem() {
		ItemStackTemplate template = this.bookItem.get();
		return template == null ? ItemStack.EMPTY : template.create();
	}

	public void markUpdated() {
		wasUpdated = true;
	}

	public boolean popUpdated() {
		boolean updated = wasUpdated;
		wasUpdated = false;
		return updated;
	}

	/**
	 * Must only be called on client
	 * 
	 * @param singleBook Hint that the book was reloaded through the button on the main page
	 */
	public void reloadContents(Level level, boolean singleBook) {
		try {
			contents = BookContentsBuilder.loadAndBuildFor(level, this, singleBook);
		} catch (Exception e) {
			VellumliAPI.LOGGER.error("Error loading and compiling book {}, using empty contents", id, e);
			contents = BookContents.empty(this, e);
		}
	}

	public final boolean advancementsEnabled() {
		return !VellumliConfig.get().disableAdvancementLocking()
				&& !VellumliConfig.get().noAdvancementBooks().contains(id.toString());
	}

	public void reloadLocks(boolean suppressToasts) {
		getContents().entries.values().forEach(BookEntry::updateLockStatus);
		getContents().categories.values().forEach(c -> c.updateLockStatus(true));

		boolean updated = popUpdated();
		if (updated && !suppressToasts && advancementsEnabled() && showToasts) {
			ClientAdvancements.sendBookToast(this);
		}
	}

	public String getOwnerName() {
		return owner.getName();
	}

	public Style getFontStyle() {
		if (useBlockyFont) {
			return Style.EMPTY;
		} else {
			return Style.EMPTY.withFont(new FontDescription.Resource(Identifier.withDefaultNamespace("uniform")));
		}
	}

	public MutableComponent getSubtitle() {
		Component editionStr;

		try {
			int ver = Integer.parseInt(version);
			if (ver == 0) {
				return Component.translatable(subtitle);
			}

			editionStr = Component.literal(numberToOrdinal(ver));
		} catch (NumberFormatException e) {
			editionStr = Component.translatable("vellumli.gui.lexicon.dev_edition");
		}

		return Component.translatable("vellumli.gui.lexicon.edition_str", editionStr);
	}

	public BookIcon getIcon() {
		if (indexIconRaw == null || indexIconRaw.isEmpty()) {
			return new BookIcon.StackIcon(getBookItem());
		} else {
			return BookIcon.from(indexIconRaw, RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
		}
	}

	private static String numberToOrdinal(int i) {
		return i % 100 == 11 || i % 100 == 12 || i % 100 == 13 ? i + "th" : i + ORDINAL_SUFFIXES[i % 10];
	}

	public BookContents getContents() {
		return contents != null ? contents : BookContents.empty(this, null);
	}
}

package com.skd.vellumli.common.book;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import org.apache.commons.lang3.tuple.Pair;

import com.skd.vellumli.api.VellumliAPI;
import com.skd.vellumli.client.book.ClientBookRegistry;
import com.skd.vellumli.common.base.VellumliConfig;
import com.skd.vellumli.xplat.IXplatAbstractions;
import com.skd.vellumli.xplat.XplatModContainer;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Predicate;

public class BookRegistry {

	public static final BookRegistry INSTANCE = new BookRegistry();
	public static final String BOOKS_LOCATION = VellumliAPI.MOD_ID + "_books";
	public static final String PATCHOULI_BOOKS_LOCATION = "patchouli_books";
	private static final String[] BOOK_FOLDERS = { BOOKS_LOCATION, PATCHOULI_BOOKS_LOCATION };

	public final Map<ResourceLocation, Book> books = new HashMap<>();
	public static final Gson GSON = new GsonBuilder()
			.registerTypeAdapter(ResourceLocation.class, new ResourceLocation.Serializer())
			.create();

	private BookRegistry() {}

	public void init() {
		Collection<XplatModContainer> mods = IXplatAbstractions.INSTANCE.getAllMods();
		Map<Pair<XplatModContainer, ResourceLocation>, String> foundBooks = new LinkedHashMap<>();
		Map<Pair<XplatModContainer, ResourceLocation>, String> foundFolders = new HashMap<>();

		for (String folder : BOOK_FOLDERS) {
			mods.forEach(mod -> {
				String id = mod.getId();
				findFiles(mod, String.format("data/%s/%s", id, folder), Files::exists,
						(path, file) -> {
							if (Files.isRegularFile(file)
									&& file.getFileName().toString().equals("book.json")) {
								String fileStr = file.toString().replaceAll("\\\\", "/");
								String relPath = fileStr
										.substring(fileStr.indexOf(folder) + folder.length() + 1);
								String bookName = relPath.substring(0, relPath.indexOf("/"));

								if (bookName.contains("/")) {
									VellumliAPI.LOGGER.warn("Ignored book.json @ {}", file);
									return true;
								}

								String assetPath = fileStr.substring(fileStr.indexOf("data/"));
								ResourceLocation bookId = ResourceLocation.fromNamespaceAndPath(id, bookName);
								Pair<XplatModContainer, ResourceLocation> key = Pair.of(mod, bookId);
								if (!foundBooks.containsKey(key)) {
									foundBooks.put(key, assetPath);
									foundFolders.put(key, folder);
								}
							}

							return true;
						}, true, 2);
			});
		}

		foundBooks.forEach((pair, file) -> {
			XplatModContainer mod = pair.getLeft();
			ResourceLocation res = pair.getRight();

			try (InputStream stream = Files.newInputStream(mod.getPath(file))) {
				loadBook(mod, res, stream, false, foundFolders.get(pair));
			} catch (Exception e) {
				VellumliAPI.LOGGER.error("Failed to load book {} defined by mod {}, skipping",
						res, mod.getId(), e);
			}
		});

		BookFolderLoader.findBooks();
		IXplatAbstractions.INSTANCE.signalBooksLoaded();
	}

	public void loadBook(XplatModContainer mod, ResourceLocation res, InputStream stream,
			boolean external) {
		loadBook(mod, res, stream, external, BOOKS_LOCATION);
	}

	public void loadBook(XplatModContainer mod, ResourceLocation res, InputStream stream,
			boolean external, String sourceFolder) {
		Reader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
		var tree = GSON.fromJson(reader, JsonObject.class);
		books.put(res, new Book(tree, mod, res, external, sourceFolder));
	}

	/**
	 * Must only be called on client
	 */
	public void reloadContents(Level level) {
		VellumliConfig.reloadBuiltinFlags();
		for (Book book : books.values()) {
			book.reloadContents(level, false);
		}
		ClientBookRegistry.INSTANCE.reloadLocks(false);
	}

	// HELPER

	public static void findFiles(XplatModContainer mod, String base, Predicate<Path> rootFilter,
			BiFunction<Path, Path, Boolean> processor, boolean visitAllFiles) {
		findFiles(mod, base, rootFilter, processor, visitAllFiles, Integer.MAX_VALUE);
	}

	public static void findFiles(XplatModContainer mod, String base, Predicate<Path> rootFilter,
			BiFunction<Path, Path, Boolean> processor, boolean visitAllFiles, int maxDepth) {
		if (mod.getId().equals("minecraft")) {
			return;
		}

		try {
			for (var root : mod.getRootPaths()) {
				walk(root.resolve(base), rootFilter, processor, visitAllFiles, maxDepth);
			}
		} catch (IOException ex) {
			throw new UncheckedIOException(ex);
		}
	}

	private static void walk(Path root, Predicate<Path> rootFilter, BiFunction<Path, Path, Boolean> processor,
			boolean visitAllFiles, int maxDepth) throws IOException {
		if (root == null || !Files.exists(root) || !rootFilter.test(root)) {
			return;
		}

		if (processor != null) {
			try (var stream = Files.walk(root, maxDepth)) {
				Iterator<Path> itr = stream.iterator();

				while (itr.hasNext()) {
					boolean keepGoing = processor.apply(root, itr.next());

					if (!visitAllFiles && !keepGoing) {
						return;
					}
				}
			}
		}
	}

}

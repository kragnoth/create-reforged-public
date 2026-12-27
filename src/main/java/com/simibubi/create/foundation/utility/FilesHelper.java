package com.simibubi.create.foundation.utility;

import net.createmod.catnip.api.lang.Lang;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.simibubi.create.Create;

public class FilesHelper {
	public static void createFolderIfMissing(Path path) {
		try {
			Files.createDirectories(path);
		} catch (IOException e) {
			Path parentPath = path.getParent() == null ? path : path.getParent();
			Create.LOGGER.warn("Could not create Folder: {}", parentPath);
		}
	}

	public static String findFirstValidFilename(String name, Path folderPath, String extension) {
		int index = 0;
		String filename;
		Path filepath;
		do {
			filename = slug(name) + ((index == 0) ? "" : "_" + index) + "." + extension;
			index++;
			filepath = folderPath.resolve(filename);
		} while (Files.exists(filepath));
		return filename;
	}

	public static String slug(String name) {
		return Lang.asId(name)
			.replaceAll("\\W+", "_");
	}
}
